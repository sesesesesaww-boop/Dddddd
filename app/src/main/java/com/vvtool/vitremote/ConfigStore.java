package com.vvtool.vitremote;
import android.content.Context;
import android.net.Uri;
import org.json.JSONObject;
final class ConfigStore {
    private static final String PREFS="remote_config_cache", KEY="config_json";
    static void save(Context c, JSONObject j){c.getSharedPreferences(PREFS,0).edit().putString(KEY,j.toString()).apply();}
    static JSONObject get(Context c){try{return new JSONObject(c.getSharedPreferences(PREFS,0).getString(KEY,"{}"));}catch(Exception e){return new JSONObject();}}
    static String https(String raw){if(raw==null)return "";Uri u=Uri.parse(raw.trim());return "https".equalsIgnoreCase(u.getScheme())&&u.getHost()!=null?u.toString():"";}
    static String website(Context c){JSONObject j=get(c);return j.optBoolean("websiteEnabled",false)?https(j.optString("websiteUrl","")):"";}
    static boolean packageEnabled(Context c,String p){JSONObject j=get(c);JSONObject ps=j.optJSONObject("packages");JSONObject item=ps==null?null:ps.optJSONObject(p);return j.optBoolean("packageDetectionEnabled",false)&&item!=null&&item.optBoolean("enabled",false);}
    private ConfigStore(){}
}
