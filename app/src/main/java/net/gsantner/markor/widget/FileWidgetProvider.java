package net.gsantner.markor.widget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.view.View;
import android.widget.RemoteViews;

import net.gsantner.markor.ApplicationObject;
import net.gsantner.markor.R;
import net.gsantner.markor.activity.openeditor.OpenFromShortcutOrWidgetActivity;
import net.gsantner.markor.model.AppSettings;
import net.gsantner.markor.model.Document;

import java.io.File;

/**
 * Widget showing the content of one file. Every widget instance remembers its own file.
 */
public class FileWidgetProvider extends AppWidgetProvider {

    private static final String PREF_NAME = "REMARKOR_FILE_WIDGET";
    private static final String PREF_PREFIX = "file_";

    private static final String PREF_HIDE_NAME_PREFIX = "hide_name_";

    private static SharedPreferences prefs(final Context context) {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static File getFile(final Context context, final int appWidgetId) {
        final String path = prefs(context).getString(PREF_PREFIX + appWidgetId, null);
        return path != null ? new File(path) : null;
    }

    public static boolean isNameShown(final Context context, final int appWidgetId) {
        return !prefs(context).getBoolean(PREF_HIDE_NAME_PREFIX + appWidgetId, false);
    }

    public static void configure(final Context context, final int appWidgetId, final File file, final boolean showName) {
        prefs(context).edit()
                .putString(PREF_PREFIX + appWidgetId, file.getAbsolutePath())
                .putBoolean(PREF_HIDE_NAME_PREFIX + appWidgetId, !showName)
                .apply();
    }

    /** Asks the launcher to place a new file widget. Returns false if that is not possible. */
    public static boolean requestPin(final Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return false;
        }
        final AppWidgetManager manager = context.getSystemService(AppWidgetManager.class);
        return manager != null && manager.isRequestPinAppWidgetSupported()
                && manager.requestPinAppWidget(new ComponentName(context, FileWidgetProvider.class), null, null);
    }

    public static boolean isReadable(final File file) {
        return file != null && file.isFile() && file.canRead();
    }

    /** Draws one widget right away, without waiting for the launcher's update broadcast. */
    public static void render(final Context context, final int appWidgetId) {
        final AppWidgetManager manager = AppWidgetManager.getInstance(context);
        if (manager != null) {
            new FileWidgetProvider().onUpdate(context, manager, new int[]{appWidgetId});
        }
    }

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        final AppSettings appSettings = AppSettings.get(context);
        final int staticFlags = PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M ? PendingIntent.FLAG_IMMUTABLE : 0);
        final int mutableFlags = PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ? PendingIntent.FLAG_MUTABLE : 0);

        for (final int appWidgetId : appWidgetIds) {
            final File file = getFile(context, appWidgetId);
            final boolean readable = isReadable(file);
            final RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.file_widget_layout);

            final int foreground = appSettings.getEditorForegroundColor();
            views.setInt(R.id.file_widget_container, "setBackgroundColor", appSettings.getEditorBackgroundColor());
            views.setTextColor(R.id.file_widget_title, foreground);
            views.setTextColor(R.id.file_widget_empty_view, foreground);
            views.setViewVisibility(R.id.file_widget_title, isNameShown(context, appWidgetId) ? View.VISIBLE : View.GONE);
            views.setTextViewText(R.id.file_widget_title, file != null ? file.getName() : context.getString(R.string.file_widget_choose));
            views.setTextViewText(R.id.file_widget_empty_view, context.getString(readable ? R.string.empty_file : R.string.file_widget_unavailable));

            // The intent data keeps the PendingIntents of different widgets apart
            final Intent serviceIntent = new Intent(context, FileWidgetService.class)
                    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId);
            serviceIntent.setData(Uri.parse(serviceIntent.toUri(Intent.URI_INTENT_SCHEME)));
            views.setRemoteAdapter(R.id.file_widget_list_view, serviceIntent);
            views.setEmptyView(R.id.file_widget_list_view, R.id.file_widget_empty_view);

            // Title opens the file, or the file chooser if there is no file to open
            final Intent titleIntent;
            if (readable) {
                titleIntent = new Intent(context, OpenFromShortcutOrWidgetActivity.class)
                        .setAction(Intent.ACTION_EDIT)
                        .putExtra(Document.EXTRA_FILE, file);
            } else {
                titleIntent = new Intent(context, FileWidgetConfigure.class)
                        .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId);
            }
            titleIntent.setData(Uri.parse("remarkor://file-widget/" + appWidgetId + "/title"));
            final PendingIntent titlePending = PendingIntent.getActivity(context, appWidgetId, titleIntent, staticFlags);
            views.setOnClickPendingIntent(R.id.file_widget_title, titlePending);
            views.setOnClickPendingIntent(R.id.file_widget_empty_view, titlePending);

            // Tapping a line opens the file at that line
            final Intent lineIntent = new Intent(context, OpenFromShortcutOrWidgetActivity.class)
                    .setAction(Intent.ACTION_EDIT)
                    .setData(Uri.parse("remarkor://file-widget/" + appWidgetId + "/line"));
            if (file != null) {
                lineIntent.putExtra(Document.EXTRA_FILE, file);
            }
            views.setPendingIntentTemplate(R.id.file_widget_list_view, PendingIntent.getActivity(context, appWidgetId, lineIntent, mutableFlags));

            appWidgetManager.updateAppWidget(appWidgetId, views);
        }

        super.onUpdate(context, appWidgetManager, appWidgetIds);
    }

    @Override
    public void onDeleted(Context context, int[] appWidgetIds) {
        final SharedPreferences.Editor editor = prefs(context).edit();
        for (final int appWidgetId : appWidgetIds) {
            editor.remove(PREF_PREFIX + appWidgetId);
            editor.remove(PREF_HIDE_NAME_PREFIX + appWidgetId);
        }
        editor.apply();
        super.onDeleted(context, appWidgetIds);
    }

    public static void updateFileWidgets() {
        final Context context = ApplicationObject.get().getApplicationContext();
        final AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
        if (appWidgetManager == null) {
            // The device does not support widgets.
            return;
        }
        final int[] appWidgetIds = appWidgetManager.getAppWidgetIds(new ComponentName(context, FileWidgetProvider.class));
        if (appWidgetIds.length == 0) {
            return;
        }

        appWidgetManager.notifyAppWidgetViewDataChanged(appWidgetIds, R.id.file_widget_list_view);

        context.sendBroadcast(new Intent(context, FileWidgetProvider.class)
                .setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, appWidgetIds));
    }
}
