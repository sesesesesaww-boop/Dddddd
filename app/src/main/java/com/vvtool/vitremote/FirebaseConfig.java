package com.vvtool.vitremote;
import android.content.Context;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;
import org.json.JSONObject;
final class FirebaseConfig {
    interface Callback { void done(boolean ok,String message); }
    static void refresh(Context c,Callback cb){
        try {
            FirebaseApp.initializeApp(c);
            Runnable read=()->FirebaseDatabase.getInstance("https://fdhddhsh-f929b-default-rtdb.firebaseio.com").getReference("websiteControl/config").addListenerForSingleValueEvent(new ValueEventListener(){
                public void onDataChange(DataSnapshot s){try{Object v=s.getValue();JSONObject j=v instanceof java.util.Map?new JSONObject((java.util.Map)v):new JSONObject();ConfigStore.save(c,j);cb.done(true,"Settings refreshed.");}catch(Exception e){cb.done(false,"Could not parse Firebase settings.");}}
                public void onCancelled(DatabaseError e){cb.done(false,"Firebase read failed: "+e.getMessage());}
            });
            FirebaseAuth a=FirebaseAuth.getInstance();if(a.getCurrentUser()!=null)read.run();else a.signInAnonymously().addOnCompleteListener(t->{if(t.isSuccessful())read.run();else cb.done(false,"Enable Anonymous sign-in in Firebase Authentication.");});
        }catch(Exception e){cb.done(false,"Firebase error: "+e.getMessage());}
    }
    private FirebaseConfig(){}
}
