package id.dot.pulse;
import android.widget.LinearLayout;
abstract class Screen {
 final MainActivity a;final Ui u;final Language l;final LinearLayout root;
 Screen(MainActivity a){this.a=a;u=a.u;l=a.lang;root=u.column();}
 String t(String en,String id){return l.t(en,id);}
 abstract void render(TelemetryEngine.Snapshot s);
 void adbChanged(){}
 void historyChanged(){}
}
