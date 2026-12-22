package com.fanni.maintenance;

import android.app.*;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import android.database.Cursor;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    Db db; LinearLayout root,body; ArrayList<Long> customerIds=new ArrayList<>();
    int blue=0xff1769aa, ink=0xff17283c, pale=0xffeef4fa;
    @Override public void onCreate(Bundle b){super.onCreate(b);db=new Db(this);if(android.os.Build.VERSION.SDK_INT>=33 && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=android.content.pm.PackageManager.PERMISSION_GRANTED) requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS},77);showHome();}
    TextView text(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(ink);t.setPadding(12,10,12,10);return t;}
    EditText field(String hint){EditText e=new EditText(this);e.setSingleLine(false);e.setHint(hint);e.setTextSize(15);e.setPadding(12,8,12,8);return e;}
    Button button(String s,Runnable r){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setOnClickListener(v->r.run());return b;}
    void base(String title){root=new LinearLayout(this);root.setOrientation(1);root.setBackgroundColor(pale);root.setPadding(14,10,14,10);setContentView(root);
        TextView h=text("فني للصيانة",24);h.setTextColor(0xffffffff);h.setBackgroundColor(blue);h.setGravity(Gravity.CENTER);root.addView(h,new LinearLayout.LayoutParams(-1,-2));
        root.addView(text(title,19));body=new LinearLayout(this);body.setOrientation(1);ScrollView sc=new ScrollView(this);sc.addView(body);root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
        root.addView(button("الرئيسية",()->showHome()));}
    void showHome(){base("إدارة صيانة الأجهزة الإلكترونية");
        body.addView(text("مرحباً بك في نظام إدارة الصيانة",18));
        body.addView(button("إضافة زبون",()->customerForm()));
        body.addView(button("قائمة الزبائن",()->customerList()));
        body.addView(button("تسجيل جهاز / عطل جديد",()->repairForm()));
        body.addView(button("الأجهزة وطلبات الصيانة",()->repairList()));
        body.addView(text("يتم حفظ بياناتك محلياً على الهاتف.",13));}
    void customerForm(){base("إضافة زبون جديد");EditText n=field("اسم الزبون *"),p=field("رقم الهاتف"),d=field("تفاصيل إضافية");body.addView(n);body.addView(p);body.addView(d);
        body.addView(button("حفظ الزبون",()->{if(n.getText().toString().trim().isEmpty()){n.setError("اكتب اسم الزبون");return;}db.addCustomer(n.getText().toString().trim(),p.getText().toString().trim(),d.getText().toString().trim());toast("تم حفظ الزبون");customerList();}));}
    void customerList(){base("الزبائن");Cursor c=db.customers();if(c.getCount()==0)body.addView(text("لا يوجد زبائن بعد.",16));
        while(c.moveToNext()){long id=c.getLong(0);body.addView(text(c.getString(1)+"\n"+c.getString(2)+"\n"+c.getString(3),16));body.addView(button("حذف الزبون",()->new AlertDialog.Builder(this).setMessage("حذف هذا الزبون؟").setPositiveButton("حذف",(a,b)->{db.deleteCustomer(id);customerList();}).setNegativeButton("إلغاء",null).show()));}c.close();}
    void repairForm(){base("تسجيل جهاز أو عطل");Cursor c=db.customers();customerIds.clear();ArrayList<String> names=new ArrayList<>();while(c.moveToNext()){customerIds.add(c.getLong(0));names.add(c.getString(1)+" - "+c.getString(2));}c.close();
        if(names.isEmpty()){body.addView(text("أضف زبوناً أولاً حتى تسجل جهازه.",16));body.addView(button("إضافة زبون",()->customerForm()));return;}
        Spinner sp=new Spinner(this);ArrayAdapter<String> ad=new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,names);sp.setAdapter(ad);body.addView(text("الزبون",15));body.addView(sp);
        EditText dev=field("نوع الجهاز / الموديل"),fault=field("نوع العطل"),notes=field("ملاحظات الفني وقطع الغيار"),cost=field("التكلفة أو المبلغ");
        body.addView(dev);body.addView(fault);body.addView(notes);body.addView(cost);
        Spinner st=new Spinner(this);String[] states={"قيد الفحص","بانتظار قطعة","قيد الإصلاح","جاهز للتسليم","تم التسليم"};st.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,states));body.addView(text("حالة الصيانة",15));body.addView(st);
        body.addView(button("حفظ طلب الصيانة",()->{if(dev.getText().toString().trim().isEmpty()){dev.setError("اكتب نوع الجهاز");return;}long id=db.addRepair(customerIds.get(sp.getSelectedItemPosition()),dev.getText().toString(),fault.getText().toString(),notes.getText().toString(),st.getSelectedItem().toString(),cost.getText().toString());toast("تم حفظ طلب الصيانة");repairList();}));}
    void repairList(){base("الأجهزة وطلبات الصيانة");Cursor c=db.repairs();if(c.getCount()==0)body.addView(text("لا توجد طلبات صيانة بعد.",16));
        while(c.moveToNext()){long id=c.getLong(0);String customer=c.getString(1),device=c.getString(2),fault=c.getString(3),notes=c.getString(4),status=c.getString(5),cost=c.getString(6);long ap=c.getLong(7);
            String info="الزبون: "+customer+"\nالجهاز: "+device+"\nالعطل: "+fault+"\nالحالة: "+status+"\nالتكلفة: "+cost+"\nملاحظات: "+notes;
            if(ap>0)info+="\nالموعد: "+new SimpleDateFormat("yyyy/MM/dd HH:mm",Locale.getDefault()).format(new Date(ap));
            TextView card=text(info,15);card.setBackgroundColor(0xffffffff);body.addView(card);
            body.addView(button("تحديد موعد / منبه",()->pickAppointment(id,device)));
            body.addView(button("حذف الطلب",()->new AlertDialog.Builder(this).setMessage("حذف طلب الصيانة؟").setPositiveButton("حذف",(a,b)->{db.deleteRepair(id);repairList();}).setNegativeButton("إلغاء",null).show()));
        }c.close();}
    void pickAppointment(long id,String device){Calendar cal=Calendar.getInstance();DatePickerDialog dp=new DatePickerDialog(this,(v,y,m,d)->{cal.set(y,m,d);new TimePickerDialog(this,(tv,h,min)->{cal.set(Calendar.HOUR_OF_DAY,h);cal.set(Calendar.MINUTE,min);cal.set(Calendar.SECOND,0);long at=cal.getTimeInMillis();db.setAppointment(id,at);AlarmScheduler.schedule(this,id,"موعد الجهاز: "+device,at);toast("تم ضبط الموعد والمنبه");repairList();},cal.get(Calendar.HOUR_OF_DAY),cal.get(Calendar.MINUTE),true).show();},cal.get(Calendar.YEAR),cal.get(Calendar.MONTH),cal.get(Calendar.DAY_OF_MONTH));dp.show();}
    void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
}
