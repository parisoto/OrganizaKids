package com.example.organizakids.session;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private static final String PREF_NAME = "organizakids";
    private static final String KEY_ROLE = "role";
    private static final String KEY_TOKEN = "token";
    private static final String KEY_PARENT_EMAIL = "parent_email";
    private static final String KEY_PARENT_PASSWORD = "parent_password";
    private static final String KEY_FAMILY_CODE = "family_code";  // ✅ adicionei esta
    private static final String KEY_CHILD_ID = "child_id";

    private final SharedPreferences prefs;

    public SessionManager(Context ctx) {
        prefs = ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    // -------- PARENT --------
    public void saveParentLocal(String nome, String email, String senha, String familyCode, String pin) {
        prefs.edit()
                .putString(KEY_PARENT_EMAIL, email)
                .putString(KEY_PARENT_PASSWORD, senha)
                .putString(KEY_FAMILY_CODE, familyCode)   // ✅ agora existe
                .putString("pin", pin)
                .apply();
    }

    public String getParentEmail() { return prefs.getString(KEY_PARENT_EMAIL, null); }
    public String getParentPassword() { return prefs.getString(KEY_PARENT_PASSWORD, null); }
    public String getFamilyCode() { return prefs.getString(KEY_FAMILY_CODE, null); }

    // -------- CHILD --------
    public void loginAsChild(long childId, String familyCode) {
        prefs.edit()
                .putString(KEY_ROLE, "CHILD")
                .putLong(KEY_CHILD_ID, childId)
                .putString(KEY_FAMILY_CODE, familyCode)
                .apply();
    }

    public long getChildId() { return prefs.getLong(KEY_CHILD_ID, -1); }

    // -------- SESSION --------
    public void saveAuth(String token, String role, String familyCode) {
        prefs.edit()
                .putString(KEY_TOKEN, token)
                .putString(KEY_ROLE, role)
                .putString(KEY_FAMILY_CODE, familyCode)
                .apply();
    }

    public String getToken() { return prefs.getString(KEY_TOKEN, null); }
    public String getRole() { return prefs.getString(KEY_ROLE, null); }

    public void clear() { prefs.edit().clear().apply(); }
}