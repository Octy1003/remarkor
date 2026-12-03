/*#######################################################
 * ReMarkor: search in the view mode (rendered page) with the accent colors.
 *
 * The WebView's own find-in-page always paints the matches orange and yellow, and that can not be changed.
 * So the matches are marked in the page itself (<mark> elements), which can have any color.
 *########################################################*/
package net.gsantner.markor.util;

import android.graphics.Color;
import android.webkit.WebView;

import androidx.core.graphics.ColorUtils;

import org.json.JSONObject;

public class ReMarkorViewSearch {
    public interface ResultListener {
        /** @param active 1-based number of the active match, 0 if none. */
        void onResult(int active, int total);
    }

    private static final String JS = ""
            + "(function(){"
            + "if(!window.__rmk){window.__rmk={hits:[],idx:-1,"
            + "style:function(a,i,t){var s=document.getElementById('rmk-style');"
            + "if(!s){s=document.createElement('style');s.id='rmk-style';document.head.appendChild(s);}"
            + "s.textContent='mark.rmk-hit{background:'+i+';color:inherit;border-radius:2px;}"
            + "mark.rmk-active{background:'+a+';color:'+t+';}';},"
            + "clear:function(){var m=document.querySelectorAll('mark.rmk-hit');"
            + "for(var k=0;k<m.length;k++){var p=m[k].parentNode;while(m[k].firstChild){p.insertBefore(m[k].firstChild,m[k]);}"
            + "p.removeChild(m[k]);p.normalize();}this.hits=[];this.idx=-1;},"
            + "res:function(){return this.hits.length?(this.idx+1)+','+this.hits.length:'0,0';},"
            + "go:function(i){var h=this.hits;if(!h.length){return this.res();}"
            + "if(this.idx>=0&&h[this.idx]){h[this.idx].forEach(function(x){x.classList.remove('rmk-active');});}"
            + "this.idx=((i%h.length)+h.length)%h.length;h[this.idx].forEach(function(x){x.classList.add('rmk-active');});"
            + "h[this.idx][0].scrollIntoView({block:'center'});return this.res();},"
            + "find:function(q){this.clear();if(!q){return this.res();}"
            + "var w=document.createTreeWalker(document.body,NodeFilter.SHOW_TEXT,{acceptNode:function(n){"
            + "var t=n.parentNode.nodeName;return(t==='SCRIPT'||t==='STYLE'||t==='NOSCRIPT')?NodeFilter.FILTER_REJECT:NodeFilter.FILTER_ACCEPT;}});"
            + "var nodes=[],text='',n;while((n=w.nextNode())){nodes.push({n:n,s:text.length});text+=n.nodeValue;}"
            + "var lt=text.toLowerCase(),lq=q.toLowerCase(),ranges=[],i=0;"
            + "while((i=lt.indexOf(lq,i))>=0){ranges.push([i,i+lq.length]);i+=lq.length;}"
            // Backwards, so the splitting of text nodes does not move the positions of the matches that are still to come
            + "var hits=[];for(var r=ranges.length-1;r>=0;r--){var a=ranges[r][0],b=ranges[r][1],parts=[];"
            + "for(var k=0;k<nodes.length;k++){var nd=nodes[k].n,s=nodes[k].s,e=s+nd.nodeValue.length;"
            + "if(e<=a||s>=b){continue;}var ls=Math.max(a,s)-s,le=Math.min(b,e)-s;"
            + "var mid=nd.splitText(ls);if(le-ls<mid.nodeValue.length){mid.splitText(le-ls);}"
            + "var m=document.createElement('mark');m.className='rmk-hit';mid.parentNode.insertBefore(m,mid);m.appendChild(mid);parts.push(m);}"
            + "if(parts.length){hits.unshift(parts);}}"
            + "this.hits=hits;return this.go(0);}};}"
            + "})();";

    private static String css(final int color) {
        return String.format("#%06X", color & 0xFFFFFF);
    }

    private static void run(final WebView webView, final String call, final ResultListener listener) {
        webView.evaluateJavascript(JS + call, value -> {
            if (listener == null || value == null) {
                return;
            }
            try {
                final String[] parts = value.replace("\"", "").split(",");
                listener.onResult(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]));
            } catch (Exception ignored) {
            }
        });
    }

    /** Marks all matches of the text (all of them with the accent color, the active one stronger) and goes to the first one. */
    public static void find(final WebView webView, final String text, final int accentColor, final ResultListener listener) {
        final int textOnAccent = ColorUtils.calculateLuminance(accentColor) > 0.5 ? Color.BLACK : Color.WHITE;
        final String rgba = String.format("rgba(%d,%d,%d,0.35)", Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor));
        run(webView, "window.__rmk.style(" + JSONObject.quote(css(accentColor)) + "," + JSONObject.quote(rgba) + ","
                + JSONObject.quote(css(textOnAccent)) + ");window.__rmk.find(" + JSONObject.quote(text == null ? "" : text) + ");", listener);
    }

    public static void next(final WebView webView, final boolean forward, final ResultListener listener) {
        run(webView, "window.__rmk.go(window.__rmk.idx" + (forward ? "+1" : "-1") + ");", listener);
    }
}
