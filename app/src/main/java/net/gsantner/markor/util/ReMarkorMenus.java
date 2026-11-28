// Added for ReMarkor
package net.gsantner.markor.util;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.view.Menu;
import android.view.MenuItem;

import androidx.appcompat.view.menu.MenuItemImpl;
import androidx.core.content.ContextCompat;

import net.gsantner.markor.R;
import net.gsantner.opoc.util.GsContextUtils;

public final class ReMarkorMenus {
    private ReMarkorMenus() {
    }

    /**
     * Icons on the toolbar follow the bar color. The ones inside the menus that open from it
     * have to follow the menu background instead. Call after tinting the whole menu.
     */
    @SuppressLint("RestrictedApi")
    public static void tintPopupIcons(final Context context, final Menu menu) {
        if (context == null || menu == null) {
            return;
        }
        final int color = ContextCompat.getColor(context, R.color.primary_text);
        for (int i = 0; i < menu.size(); i++) {
            final MenuItem item = menu.getItem(i);
            final boolean onToolbar = item instanceof MenuItemImpl
                    && (((MenuItemImpl) item).requiresActionButton() || ((MenuItemImpl) item).requestsActionButton());
            if (!onToolbar) {
                final Drawable icon = item.getIcon();
                GsContextUtils.instance.tintDrawable(icon, color);
            }
            // Everything in a submenu is shown in a menu
            if (item.hasSubMenu()) {
                GsContextUtils.instance.tintMenuItems(item.getSubMenu(), true, color);
            }
        }
    }
}
