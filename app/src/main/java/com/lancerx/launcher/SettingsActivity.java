package com.lancerx.launcher;

import android.app.Activity;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.SpinnerAdapter;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import com.lancerx.launcher.BtPair;
import com.lancerx.launcher.CarView;
import com.lancerx.launcher.LightsMonitor;
import com.lancerx.launcher.SysProbe;
import com.lancerx.launcher.gfx.CarRenderer;
import com.lancerx.launcher.gfx.Designs;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class SettingsActivity extends Activity {
    private static final int BG = -16447476;
    private static final int CARD = -16052202;
    private static final int LINE = -15064532;
    private static final int RED = -1894357;
    private static final int SUB = -7431506;
    private static final int TXT = -1380105;
    private LinearLayout advBox;
    private Button advToggle;
    private TextView btInfo;
    private TextView btStatus;
    private List<SysProbe.Change> changes;
    private LinearLayout col;
    private TextView diag;
    private TextView gpsStatus;
    private float k;
    private long lastApply;
    private TextView mediaStatus;
    private LightsMonitor mon;
    private LinearLayout obdCard;
    private LinearLayout obdListHolder;
    private EditText obdMacEdit;
    private TextView obdStatus;
    private TextView obdTest;
    private BtPair pair;
    private int pickedChange;
    private BluetoothDevice pickedDev;
    private CarView preview;
    private LinearLayout probeSpinnerHolder;
    private TextView probeStatus;
    private TextView qualityStatus;
    private SeekBar sbH;
    private SeekBar sbS;
    private SeekBar sbV;
    private Map<String, String> snapA;
    private ScrollView svRef;
    private ViewGroup tgt;
    private TextView weatherStatus;
    private final Handler h = new Handler(Looper.getMainLooper());
    private final List<BluetoothDevice> btDevs = new ArrayList();
    private final List<Swatch> swatches = new ArrayList();
    private final List<View> neonChips = new ArrayList();
    private final Runnable refresh = new Runnable() { // from class: com.lancerx.launcher.SettingsActivity.68
        @Override // java.lang.Runnable
        public void run() {
            String str;
            String str2;
            SettingsActivity.this.diag.setText(SettingsActivity.this.mon.diagnostics());
            if (SettingsActivity.this.qualityStatus != null) {
                SettingsActivity.this.qualityStatus.setText("Ahora: " + CarView.qualityInfo);
            }
            TextView textView = SettingsActivity.this.gpsStatus;
            if (Telemetry.hasLocationPermission()) {
                str = String.format(Locale.US, "GPS: permiso concedido · velocidad %.0f km/h · viaje %.1f km", Float.valueOf(Telemetry.speedKmh()), Float.valueOf(Telemetry.tripKm));
            } else {
                str = "GPS: sin permiso de ubicación";
            }
            textView.setText(str);
            SettingsActivity.this.obdStatus.setText(Telemetry.obdStatus);
            BluetoothAdapter defaultAdapter = BluetoothAdapter.getDefaultAdapter();
            TextView textView2 = SettingsActivity.this.btInfo;
            if (defaultAdapter == null) {
                str2 = "Bluetooth de Android: NO disponible para apps en esta unidad (su Bluetooth es un módulo aparte)";
            } else {
                str2 = "Bluetooth de Android: " + (defaultAdapter.isEnabled() ? "encendido" : "APAGADO");
            }
            textView2.setText(str2);
            SettingsActivity.this.weatherStatus.setText("Clima: " + Weather.status);
            SettingsActivity.this.mediaStatus.setText(MediaHelper.diagnostics());
            SettingsActivity.this.h.postDelayed(this, 1000L);
        }
    };

    private interface SeekDone {
        void onValue(int i, boolean z);
    }

    private interface SeekFmt {
        String fmt(int i);
    }

    private interface SpinDone {
        void onPick(int i);
    }

    public int u(float f) {
        return Math.round(this.k * f);
    }

    private TextView text(String str, float f, int i, boolean z) {
        TextView textView = new TextView(this);
        textView.setText(str);
        textView.setTextColor(i);
        textView.setTextSize(0, this.k * f);
        if (z) {
            textView.setTypeface(Typeface.DEFAULT_BOLD);
        }
        return textView;
    }

    private GradientDrawable rounded(int i, int i2, float f) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(i);
        gradientDrawable.setCornerRadius(this.k * f);
        if (i2 != 0) {
            gradientDrawable.setStroke(Math.max(1, u(1.0f)), i2);
        }
        return gradientDrawable;
    }

    private LinearLayout section(String str) {
        TextView text = text(str.toUpperCase(Locale.getDefault()), 14.0f, RED, true);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = u(20.0f);
        layoutParams.bottomMargin = u(6.0f);
        layoutParams.leftMargin = u(4.0f);
        this.tgt.addView(text, layoutParams);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setBackgroundDrawable(rounded(CARD, LINE, 16.0f));
        linearLayout.setPadding(u(16.0f), u(8.0f), u(16.0f), u(10.0f));
        this.tgt.addView(linearLayout, new LinearLayout.LayoutParams(-1, -2));
        return linearLayout;
    }

    private void sub(LinearLayout linearLayout, String str) {
        TextView text = text(str, 13.0f, SUB, false);
        text.setPadding(0, u(2.0f), 0, u(6.0f));
        linearLayout.addView(text);
    }

    private Switch toggle(LinearLayout linearLayout, String str, final String str2, boolean z, final Runnable runnable) {
        Switch r0 = new Switch(this);
        r0.setText(str);
        r0.setTextColor(TXT);
        r0.setTextSize(0, 16.0f * this.k);
        r0.setChecked(Prefs.getb(str2, z));
        r0.setPadding(0, u(10.0f), 0, u(10.0f));
        r0.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.lancerx.launcher.SettingsActivity.1
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton compoundButton, boolean z2) {
                Prefs.put(str2, z2);
                if (runnable != null) {
                    runnable.run();
                }
            }
        });
        linearLayout.addView(r0, new LinearLayout.LayoutParams(-1, -2));
        return r0;
    }

    private SeekBar seek(LinearLayout linearLayout, String str, final int i, int i2, int i3, final SeekFmt seekFmt, final SeekDone seekDone) {
        final TextView text = text(str + ": " + seekFmt.fmt(i3), 15.0f, TXT, false);
        text.setPadding(0, u(8.0f), 0, 0);
        linearLayout.addView(text);
        SeekBar seekBar = new SeekBar(this);
        seekBar.setMax(i2 - i);
        seekBar.setProgress(i3 - i);
        seekBar.setPadding(u(14.0f), u(6.0f), u(14.0f), u(6.0f));
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() { // from class: com.lancerx.launcher.SettingsActivity.2
            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onProgressChanged(SeekBar seekBar2, int i4, boolean z) {
                text.setText(SettingsActivity.label(text) + ": " + seekFmt.fmt(i + i4));
                if (z) {
                    seekDone.onValue(i + i4, false);
                }
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStartTrackingTouch(SeekBar seekBar2) {
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStopTrackingTouch(SeekBar seekBar2) {
                seekDone.onValue(seekBar2.getProgress() + i, true);
            }
        });
        linearLayout.addView(seekBar, new LinearLayout.LayoutParams(-1, -2));
        return seekBar;
    }

    public static String label(TextView textView) {
        String charSequence = textView.getText().toString();
        int lastIndexOf = charSequence.lastIndexOf(": ");
        return lastIndexOf < 0 ? charSequence : charSequence.substring(0, lastIndexOf);
    }

    private Spinner spinner(LinearLayout linearLayout, String str, String[] strArr, int i, final SpinDone spinDone) {
        TextView text = text(str, 15.0f, TXT, false);
        text.setPadding(0, u(8.0f), 0, u(2.0f));
        linearLayout.addView(text);
        Spinner spinner = new Spinner(this);
        ArrayAdapter arrayAdapter = new ArrayAdapter(this, android.R.layout.simple_spinner_item, strArr);
        arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter((SpinnerAdapter) arrayAdapter);
        spinner.setSelection(i);
        final boolean[] zArr = {true};
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() { // from class: com.lancerx.launcher.SettingsActivity.3
            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onItemSelected(AdapterView<?> adapterView, View view, int i2, long j) {
                if (!zArr[0]) {
                    spinDone.onPick(i2);
                } else {
                    zArr[0] = false;
                }
            }

            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onNothingSelected(AdapterView<?> adapterView) {
            }
        });
        linearLayout.addView(spinner, new LinearLayout.LayoutParams(-1, u(48.0f)));
        return spinner;
    }

    private Button button(LinearLayout linearLayout, String str, final Runnable runnable) {
        Button button = new Button(this);
        button.setText(str);
        button.setAllCaps(false);
        button.setTextColor(TXT);
        button.setTextSize(0, 15.0f * this.k);
        button.setBackgroundDrawable(rounded(-15327962, LINE, 12.0f));
        button.setPadding(u(14.0f), u(10.0f), u(14.0f), u(10.0f));
        button.setOnClickListener(new View.OnClickListener() { // from class: com.lancerx.launcher.SettingsActivity.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                runnable.run();
            }
        });
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = u(8.0f);
        linearLayout.addView(button, layoutParams);
        return button;
    }

    private EditText edit(LinearLayout linearLayout, String str, final String str2, String str3, int i) {
        TextView text = text(str, 14.0f, SUB, false);
        text.setPadding(0, u(8.0f), 0, 0);
        linearLayout.addView(text);
        EditText editText = new EditText(this);
        editText.setText(Prefs.gets(str2, ""));
        editText.setHint(str3);
        editText.setHintTextColor(-11905691);
        editText.setTextColor(TXT);
        editText.setSingleLine(true);
        editText.setInputType(i);
        editText.setTextSize(0, 15.0f * this.k);
        editText.addTextChangedListener(new TextWatcher() { // from class: com.lancerx.launcher.SettingsActivity.5
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence charSequence, int i2, int i3, int i4) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence charSequence, int i2, int i3, int i4) {
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable editable) {
                Prefs.put(str2, editable.toString());
            }
        });
        linearLayout.addView(editText, new LinearLayout.LayoutParams(-1, -2));
        return editText;
    }

    public void toast(String str) {
        Toast.makeText(this, str, 0).show();
    }

    private final class Swatch extends View {
        final String name;
        private final Paint p;
        final int rgb;

        Swatch(Context context, String str, int i) {
            super(context);
            this.p = new Paint(1);
            this.name = str;
            this.rgb = i;
            setOnClickListener(new View.OnClickListener() { // from class: com.lancerx.launcher.SettingsActivity.Swatch.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    SettingsActivity.this.chooseColor(Swatch.this.rgb);
                }
            });
        }

        @Override // android.view.View
        protected void onDraw(Canvas canvas) {
            float width = getWidth();
            float height = getHeight();
            float min = (Math.min(width, 0.62f * height) / 2.0f) - SettingsActivity.this.u(3.0f);
            float f = width / 2.0f;
            float f2 = height * 0.36f;
            boolean z = Prefs.carColor() == this.rgb;
            if (z) {
                this.p.setStyle(Paint.Style.STROKE);
                this.p.setStrokeWidth(SettingsActivity.this.u(3.0f));
                this.p.setColor(-1);
                canvas.drawCircle(f, f2, SettingsActivity.this.u(3.0f) + min, this.p);
            }
            this.p.setStyle(Paint.Style.FILL);
            if (this.rgb == 0) {
                this.p.setShader(new RadialGradient(f - (0.3f * min), f2 - (0.3f * min), 1.6f * min, new int[]{-1775636, -7695972, -11906981}, new float[]{CarRenderer.EXT_T, 0.6f, 1.0f}, Shader.TileMode.CLAMP));
            } else {
                int i = (-16777216) | this.rgb;
                this.p.setShader(new RadialGradient(f - (0.3f * min), f2 - (0.3f * min), 1.7f * min, new int[]{SettingsActivity.lighten(i), i, SettingsActivity.darken(i)}, new float[]{CarRenderer.EXT_T, 0.55f, 1.0f}, Shader.TileMode.CLAMP));
            }
            canvas.drawCircle(f, f2, min, this.p);
            this.p.setShader(null);
            this.p.setColor(z ? -1 : SettingsActivity.SUB);
            this.p.setTextAlign(Paint.Align.CENTER);
            this.p.setTextSize(12.0f * SettingsActivity.this.k);
            canvas.drawText(this.name, f, height - SettingsActivity.this.u(4.0f), this.p);
        }
    }

    public static int lighten(int i) {
        return Color.rgb(Math.min(255, Color.red(i) + 70), Math.min(255, Color.green(i) + 70), Math.min(255, Color.blue(i) + 70));
    }

    public static int darken(int i) {
        return Color.rgb((Color.red(i) * 6) / 10, (Color.green(i) * 6) / 10, (Color.blue(i) * 6) / 10);
    }

    public void chooseColor(int i) {
        Prefs.put(Prefs.CAR_COLOR, i);
        if (i != 0) {
            float[] fArr = new float[3];
            Color.RGBToHSV((i >> 16) & 255, (i >> 8) & 255, i & 255, fArr);
            Prefs.put(Prefs.CAR_H, fArr[0]);
            Prefs.put(Prefs.CAR_S, fArr[1]);
            Prefs.put(Prefs.CAR_V, fArr[2]);
            if (this.sbH != null) {
                this.sbH.setProgress(Math.round(fArr[0]));
                this.sbS.setProgress(Math.round(fArr[1] * 100.0f));
                this.sbV.setProgress(Math.round(fArr[2] * 100.0f));
            }
        }
        this.preview.applyColor();
        Iterator<Swatch> it = this.swatches.iterator();
        while (it.hasNext()) {
            it.next().invalidate();
        }
    }

    public void customColor(boolean z) {
        long currentTimeMillis = System.currentTimeMillis();
        if (z || currentTimeMillis - this.lastApply >= 150) {
            this.lastApply = currentTimeMillis;
            float progress = this.sbH.getProgress();
            float progress2 = this.sbS.getProgress() / 100.0f;
            float progress3 = this.sbV.getProgress() / 100.0f;
            Prefs.put(Prefs.CAR_H, progress);
            Prefs.put(Prefs.CAR_S, progress2);
            Prefs.put(Prefs.CAR_V, progress3);
            int hsvToRgb = Prefs.hsvToRgb(progress, progress2, progress3);
            if (hsvToRgb == 0) {
                hsvToRgb = 65793;
            }
            Prefs.put(Prefs.CAR_COLOR, hsvToRgb);
            this.preview.applyColor();
            Iterator<Swatch> it = this.swatches.iterator();
            while (it.hasNext()) {
                it.next().invalidate();
            }
        }
    }

    private final class PreviewBox extends FrameLayout {
        PreviewBox(Context context) {
            super(context);
        }

        @Override // android.view.View
        protected void onSizeChanged(int i, int i2, int i3, int i4) {
            super.onSizeChanged(i, i2, i3, i4);
            float min = Math.min(i / 788.0f, i2 / 368.0f) * 0.98f;
            SettingsActivity.this.preview.layout(0, 0, i, i2);
            SettingsActivity.this.preview.setGeometry(min, ((i - (788.0f * min)) / 2.0f) + (14.0f * min), ((i2 - (368.0f * min)) / 2.0f) + (CarRenderer.EXT_T * min));
        }

        @Override // android.widget.FrameLayout, android.view.ViewGroup, android.view.View
        protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
            super.onLayout(z, i, i2, i3, i4);
            onSizeChanged(i3 - i, i4 - i2, 0, 0);
        }
    }

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        Prefs.init(this);
        requestWindowFeature(1);
        getWindow().setBackgroundDrawableResource(R.color.window_bg);
        DisplayMetrics displayMetrics = getResources().getDisplayMetrics();
        this.k = Math.max(0.8f, Math.min(2.2f, Math.min(displayMetrics.widthPixels, displayMetrics.heightPixels) / 600.0f));
        boolean z = ((float) displayMetrics.widthPixels) > ((float) displayMetrics.heightPixels) * 1.25f;
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(z ? 0 : 1);
        linearLayout.setBackgroundColor(BG);
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        linearLayout2.setGravity(1);
        linearLayout2.setPadding(u(14.0f), u(14.0f), u(14.0f), u(10.0f));
        TextView text = text("Ajustes del Launcher", 24.0f, TXT, true);
        text.setGravity(17);
        linearLayout2.addView(text);
        TextView text2 = text("Toca el auto para probar las luces · arrástralo para girarlo", 13.0f, SUB, false);
        text2.setGravity(17);
        text2.setPadding(0, u(4.0f), 0, u(4.0f));
        linearLayout2.addView(text2);
        PreviewBox previewBox = new PreviewBox(this);
        this.preview = new CarView(this);
        this.preview.forcePlatform = true;
        previewBox.addView(this.preview, new FrameLayout.LayoutParams(-1, -1));
        linearLayout2.addView(previewBox, new LinearLayout.LayoutParams(-1, z ? 0 : u(230.0f), z ? 1.0f : CarRenderer.EXT_T));
        Button button = new Button(this);
        button.setText("‹  Volver al inicio");
        button.setAllCaps(false);
        button.setTextColor(-1);
        button.setTextSize(0, 16.0f * this.k);
        button.setBackgroundDrawable(rounded(RED, 0, 14.0f));
        button.setOnClickListener(new View.OnClickListener() { // from class: com.lancerx.launcher.SettingsActivity.6
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SettingsActivity.this.finish();
            }
        });
        if (z) {
            linearLayout2.addView(button, new LinearLayout.LayoutParams(-1, u(52.0f)));
        }
        ScrollView scrollView = new ScrollView(this);
        this.svRef = scrollView;
        this.col = new LinearLayout(this);
        this.col.setOrientation(1);
        this.col.setPadding(u(14.0f), u(6.0f), u(14.0f), u(24.0f));
        scrollView.addView(this.col, new FrameLayout.LayoutParams(-1, -2));
        this.tgt = this.col;
        buildDesign();
        buildColor();
        buildNeon();
        buildRotation();
        buildLightsSimple();
        buildUnits();
        buildObdSimple();
        buildWeatherSimple();
        buildMusicSimple();
        buildSystemSimple();
        buildExtras();
        final LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(1);
        linearLayout3.setVisibility(8);
        this.advBox = linearLayout3;
        final Button button2 = button(this.col, "Opciones avanzadas  ▾", new Runnable() { // from class: com.lancerx.launcher.SettingsActivity.7
            @Override // java.lang.Runnable
            public void run() {
            }
        });
        this.advToggle = button2;
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.lancerx.launcher.SettingsActivity.8
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                boolean z2 = linearLayout3.getVisibility() != 0;
                linearLayout3.setVisibility(z2 ? 0 : 8);
                button2.setText(z2 ? "Opciones avanzadas  ▴" : "Opciones avanzadas  ▾");
            }
        });
        this.col.addView(linearLayout3, new LinearLayout.LayoutParams(-1, -2));
        this.tgt = linearLayout3;
        buildColorAdv();
        buildNeonAdv();
        buildRotationAdv();
        buildLights();
        buildData();
        buildObdAdv();
        buildWeather();
        buildSystem();
        buildExtras();
        this.tgt = this.col;
        if (!z) {
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, u(52.0f));
            layoutParams.topMargin = u(16.0f);
            this.col.addView(button, layoutParams);
        }
        if (z) {
            linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(0, -1, 4.0f));
            linearLayout.addView(scrollView, new LinearLayout.LayoutParams(0, -1, 6.0f));
        } else {
            linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(-1, -2));
            linearLayout.addView(scrollView, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        }
        setContentView(linearLayout);
        this.mon = new LightsMonitor(this);
        this.mon.setListener(new LightsMonitor.Listener() { // from class: com.lancerx.launcher.SettingsActivity.9
            @Override // com.lancerx.launcher.LightsMonitor.Listener
            public void onLightsChanged(boolean z2) {
                SettingsActivity.this.preview.setLights(z2);
            }
        });
        this.preview.setListener(new CarView.Listener() { // from class: com.lancerx.launcher.SettingsActivity.10
            @Override // com.lancerx.launcher.CarView.Listener
            public void onCarTap() {
                SettingsActivity.this.mon.toggleOverride();
            }

            @Override // com.lancerx.launcher.CarView.Listener
            public void onCarLongPress() {
            }
        });
    }

    private void buildDesign() {
        LinearLayout section = section("Diseño de la pantalla principal");
        sub(section, "Elige cómo se ve tu pantalla de inicio. El auto, su color y el neón se adaptan a todos.");
        String[] strArr = new String[Designs.COUNT];
        for (int i = 0; i < strArr.length; i++) {
            strArr[i] = (i + 1) + ".  " + Designs.NAMES[i];
        }
        spinner(section, "Diseño", strArr, Math.max(0, Math.min(Designs.COUNT - 1, Prefs.geti(Prefs.DESIGN, 0))), new SpinDone() { // from class: com.lancerx.launcher.SettingsActivity.11
            @Override // com.lancerx.launcher.SettingsActivity.SpinDone
            public void onPick(int i2) {
                Prefs.put(Prefs.DESIGN, i2);
                SettingsActivity.this.preview.setAnimating(true);
                SettingsActivity.this.toast("Diseño: " + Designs.NAMES[i2]);
            }
        });
    }

    private void buildLightsSimple() {
        LinearLayout section = section("Luces del auto");
        sub(section, "Las luces del auto en pantalla se encienden cuando enciendes las del coche. Toca el auto de arriba para probarlas.");
        spinner(section, "Modo", new String[]{"Automático", "Siempre encendidas", "Siempre apagadas"}, Prefs.geti(Prefs.LIGHTS_MODE, 0), new SpinDone() { // from class: com.lancerx.launcher.SettingsActivity.12
            @Override // com.lancerx.launcher.SettingsActivity.SpinDone
            public void onPick(int i) {
                Prefs.put(Prefs.LIGHTS_MODE, i);
                if (SettingsActivity.this.mon != null) {
                    SettingsActivity.this.mon.reloadSources();
                }
            }
        });
    }

    private void buildUnits() {
        LinearLayout section = section("Velocidad y ubicación");
        spinner(section, "Unidades", new String[]{"km/h · km", "mph · mi"}, Prefs.getb(Prefs.UNIT_MPH, false) ? 1 : 0, new SpinDone() { // from class: com.lancerx.launcher.SettingsActivity.13
            @Override // com.lancerx.launcher.SettingsActivity.SpinDone
            public void onPick(int i) {
                Prefs.put(Prefs.UNIT_MPH, i == 1);
            }
        });
        button(section, "Dar permiso de ubicación (GPS: velocidad, distancia y clima)", new Runnable() { // from class: com.lancerx.launcher.SettingsActivity.14
            @Override // java.lang.Runnable
            public void run() {
                if (Build.VERSION.SDK_INT < 23) {
                    SettingsActivity.this.toast("En esta versión de Android el permiso ya viene concedido");
                } else {
                    SettingsActivity.this.requestPermissions(new String[]{"android.permission.ACCESS_FINE_LOCATION", "android.permission.ACCESS_COARSE_LOCATION"}, 5);
                }
            }
        });
    }

    private void buildObdSimple() {
        LinearLayout section = section("Adaptador OBD-II");
        sub(section, "Conecta tu escáner Bluetooth para ver temperatura, voltaje, consumo y fallas del motor.");
        toggle(section, "Usar adaptador OBD-II", Prefs.OBD_ON, false, new Runnable() { // from class: com.lancerx.launcher.SettingsActivity.15
            @Override // java.lang.Runnable
            public void run() {
                Telemetry.startObd();
            }
        });
        button(section, "Buscar y conectar mi adaptador", new Runnable() { // from class: com.lancerx.launcher.SettingsActivity.16
            @Override // java.lang.Runnable
            public void run() {
                SettingsActivity.this.advBox.setVisibility(0);
                if (SettingsActivity.this.advToggle != null) {
                    SettingsActivity.this.advToggle.setText("Opciones avanzadas  ▴");
                }
                SettingsActivity.this.svRef.post(new Runnable() { // from class: com.lancerx.launcher.SettingsActivity.16.1
                    @Override // java.lang.Runnable
                    public void run() {
                        SettingsActivity.this.svRef.smoothScrollTo(0, (SettingsActivity.this.advBox.getTop() + SettingsActivity.this.obdCard.getTop()) - SettingsActivity.this.u(10.0f));
                    }
                });
            }
        });
    }

    private void buildWeatherSimple() {
        LinearLayout section = section("Clima");
        sub(section, "Usa tu ubicación. Si tu pantalla no tiene GPS, escribe tu ciudad.");
        button(section, "Buscar ciudad y guardar", new AnonymousClass17(edit(section, "Ciudad", Prefs.W_CITY, "Guadalajara", 1)));
    }

    /* renamed from: com.lancerx.launcher.SettingsActivity$17, reason: invalid class name */
    class AnonymousClass17 implements Runnable {
        final /* synthetic */ EditText val$e;

        AnonymousClass17(EditText editText) {
            this.val$e = editText;
        }

        @Override // java.lang.Runnable
        public void run() {
            final String trim = this.val$e.getText().toString().trim();
            if (trim.length() >= 2) {
                new Thread(new Runnable() { // from class: com.lancerx.launcher.SettingsActivity.17.1
                    @Override // java.lang.Runnable
                    public void run() {
                        final String[] geocode = Weather.geocode(trim);
                        SettingsActivity.this.h.post(new Runnable() { // from class: com.lancerx.launcher.SettingsActivity.17.1.1
                            @Override // java.lang.Runnable
                            public void run() {
                                if (geocode == null) {
                                    SettingsActivity.this.toast("No se encontró la ciudad (¿hay internet?)");
                                    return;
                                }
                                Prefs.put(Prefs.W_CITY, geocode[0]);
                                Prefs.put(Prefs.W_LAT, Float.parseFloat(geocode[1]));
                                Prefs.put(Prefs.W_LON, Float.parseFloat(geocode[2]));
                                Prefs.put(Prefs.W_MANUAL, true);
                                Weather.updatedAt = 0L;
                                AnonymousClass17.this.val$e.setText(geocode[0]);
                                SettingsActivity.this.toast("Ciudad: " + geocode[0]);
                            }
                        });
                    }
                }).start();
            }
        }
    }

    private void buildMusicSimple() {
        LinearLayout section = section("Música");
        sub(section, "Para ver la canción y la portada de cualquier reproductor, activa el acceso a notificaciones.");
        button(section, "Activar acceso a notificaciones", new Runnable() { // from class: com.lancerx.launcher.SettingsActivity.18
            @Override // java.lang.Runnable
            public void run() {
                if (MediaHelper.tryEnableListener(SettingsActivity.this)) {
                    MediaHelper.retry();
                    SettingsActivity.this.toast("Acceso activado");
                    return;
                }
                Intent intent = new Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS");
                if (SettingsActivity.this.getPackageManager().resolveActivity(intent, 0) == null) {
                    SettingsActivity.this.toast("Esta pantalla oculta ese ajuste: abre «Opciones avanzadas» para ver cómo activarlo");
                } else {
                    SettingsActivity.this.startActivity(intent);
                }
            }
        });
    }

    /** Intro, ahorro de energía y actualizaciones (v3.9.1). */
    private void buildExtras() {
        LinearLayout section = section("Inicio, ahorro y actualizaciones");
        toggle(section, "Animación de inicio (faros, tacómetro y auto)", Prefs.INTRO, true, null);
        toggle(section, "Sonido de la animación (se omite si suena música)", Prefs.INTRO_SOUND, true, null);
        toggle(section, "Ahorro de energía (auto 3D a 20 fps en reposo)", Prefs.ECO, true, null);
        sub(section, "Versión instalada: " + Updater.installedName(this) + " (" + Updater.installedCode(this) + ")");
        button(section, "Buscar actualizaciones", new Runnable() {
            @Override
            public void run() {
                Updater.check(SettingsActivity.this);
            }
        });
    }

    private void buildSystemSimple() {
        LinearLayout section = section("Sistema");
        toggle(section, "Usar íconos reales de las apps", Prefs.REAL_ICONS, true, null);
        toggle(section, "Pantalla completa (ocultar barras)", Prefs.HIDE_BARS, true, null);
        button(section, "Establecer como launcher predeterminado", new Runnable() { // from class: com.lancerx.launcher.SettingsActivity.19
            @Override // java.lang.Runnable
            public void run() {
                try {
                    if (Build.VERSION.SDK_INT >= 21) {
                        SettingsActivity.this.startActivity(new Intent("android.settings.HOME_SETTINGS"));
                    } else {
                        SettingsActivity.this.startActivity(new Intent("android.intent.action.MAIN").addCategory("android.intent.category.HOME"));
                    }
                } catch (Throwable th) {
                    SettingsActivity.this.startActivity(new Intent("android.intent.action.MAIN").addCategory("android.intent.category.HOME"));
                }
            }
        });
    }

    private void buildColor() {
        LinearLayout section = section("Color del auto");
        sub(section, "Solo cambia la pintura; reflejos, vidrios, llantas y parrilla se conservan.");
        LinearLayout linearLayout = null;
        for (int i = 0; i < Prefs.COLOR_NAMES.length; i++) {
            if (i % 6 == 0) {
                linearLayout = new LinearLayout(this);
                linearLayout.setOrientation(0);
                section.addView(linearLayout, new LinearLayout.LayoutParams(-1, u(84.0f)));
            }
            Swatch swatch = new Swatch(this, Prefs.COLOR_NAMES[i], Prefs.COLOR_RGB[i]);
            this.swatches.add(swatch);
            linearLayout.addView(swatch, new LinearLayout.LayoutParams(0, -1, 1.0f));
        }
    }

    private void buildColorAdv() {
        LinearLayout section = section("Color personalizado del auto");
        this.sbH = seek(section, "Tono", 0, CarRenderer.N, Math.round(Prefs.getf(Prefs.CAR_H, CarRenderer.EXT_T)), new SeekFmt() { // from class: com.lancerx.launcher.SettingsActivity.20
            @Override // com.lancerx.launcher.SettingsActivity.SeekFmt
            public String fmt(int i) {
                return i + "°";
            }
        }, new SeekDone() { // from class: com.lancerx.launcher.SettingsActivity.21
            @Override // com.lancerx.launcher.SettingsActivity.SeekDone
            public void onValue(int i, boolean z) {
                SettingsActivity.this.customColor(z);
            }
        });
        this.sbS = seek(section, "Saturación", 0, 100, Math.round(Prefs.getf(Prefs.CAR_S, 0.9f) * 100.0f), new SeekFmt() { // from class: com.lancerx.launcher.SettingsActivity.22
            @Override // com.lancerx.launcher.SettingsActivity.SeekFmt
            public String fmt(int i) {
                return i + "%";
            }
        }, new SeekDone() { // from class: com.lancerx.launcher.SettingsActivity.23
            @Override // com.lancerx.launcher.SettingsActivity.SeekDone
            public void onValue(int i, boolean z) {
                SettingsActivity.this.customColor(z);
            }
        });
        this.sbV = seek(section, "Brillo", 5, 100, Math.max(5, Math.round(Prefs.getf(Prefs.CAR_V, 0.8f) * 100.0f)), new SeekFmt() { // from class: com.lancerx.launcher.SettingsActivity.24
            @Override // com.lancerx.launcher.SettingsActivity.SeekFmt
            public String fmt(int i) {
                return i + "%";
            }
        }, new SeekDone() { // from class: com.lancerx.launcher.SettingsActivity.25
            @Override // com.lancerx.launcher.SettingsActivity.SeekDone
            public void onValue(int i, boolean z) {
                SettingsActivity.this.customColor(z);
            }
        });
    }

    private void buildNeon() {
        LinearLayout section = section("Neón bajo el auto");
        sub(section, "Luz de colores en el piso alrededor del auto, como un kit de neón. Gira junto con el auto.");
        toggle(section, "Activar neón", Prefs.NEON_ON, true, new Runnable() { // from class: com.lancerx.launcher.SettingsActivity.26
            @Override // java.lang.Runnable
            public void run() {
                SettingsActivity.this.preview.setAnimating(true);
            }
        });
        spinner(section, "Efecto", new String[]{"Respiración (sube y baja suave)", "Fijo", "Arcoíris (cambia de color solo)"}, Prefs.geti(Prefs.NEON_MODE, 0), new SpinDone() { // from class: com.lancerx.launcher.SettingsActivity.27
            @Override // com.lancerx.launcher.SettingsActivity.SpinDone
            public void onPick(int i) {
                Prefs.put(Prefs.NEON_MODE, i);
                SettingsActivity.this.preview.setAnimating(true);
            }
        });
        LinearLayout linearLayout = null;
        for (int i = 0; i < Prefs.NEON_NAMES.length; i++) {
            if (i % 5 == 0) {
                linearLayout = new LinearLayout(this);
                linearLayout.setOrientation(0);
                section.addView(linearLayout, new LinearLayout.LayoutParams(-1, u(84.0f)));
            }
            NeonChip neonChip = new NeonChip(this, Prefs.NEON_NAMES[i], Prefs.NEON_RGB[i]);
            this.neonChips.add(neonChip);
            linearLayout.addView(neonChip, new LinearLayout.LayoutParams(0, -1, 1.0f));
        }
    }

    private void buildNeonAdv() {
        LinearLayout section = section("Neón: ajuste fino");
        int iVar = Prefs.geti(Prefs.NEON_COLOR, 1986815);
        float[] fArr = new float[3];
        Color.RGBToHSV((iVar >> 16) & 255, (iVar >> 8) & 255, iVar & 255, fArr);
        seek(section, "Tono", 0, CarRenderer.N, Math.round(fArr[0]), new SeekFmt() { // from class: com.lancerx.launcher.SettingsActivity.28
            @Override // com.lancerx.launcher.SettingsActivity.SeekFmt
            public String fmt(int i) {
                return i + "°";
            }
        }, new SeekDone() { // from class: com.lancerx.launcher.SettingsActivity.29
            @Override // com.lancerx.launcher.SettingsActivity.SeekDone
            public void onValue(int i, boolean z) {
                SettingsActivity.this.setNeon(Prefs.hsvToRgb(i, 1.0f, 1.0f));
            }
        });
        seek(section, "Intensidad", 20, 100, Math.round(Prefs.getf(Prefs.NEON_LEVEL, 100.0f)), new SeekFmt() { // from class: com.lancerx.launcher.SettingsActivity.30
            @Override // com.lancerx.launcher.SettingsActivity.SeekFmt
            public String fmt(int i) {
                return i + "%";
            }
        }, new SeekDone() { // from class: com.lancerx.launcher.SettingsActivity.31
            @Override // com.lancerx.launcher.SettingsActivity.SeekDone
            public void onValue(int i, boolean z) {
                Prefs.put(Prefs.NEON_LEVEL, i);
                SettingsActivity.this.preview.setAnimating(true);
            }
        });
        seek(section, "Velocidad: segundos por ciclo", 1, 10, Math.round(Prefs.getf(Prefs.NEON_SPEED, 3.5f)), new SeekFmt() { // from class: com.lancerx.launcher.SettingsActivity.32
            @Override // com.lancerx.launcher.SettingsActivity.SeekFmt
            public String fmt(int i) {
                return i + " s";
            }
        }, new SeekDone() { // from class: com.lancerx.launcher.SettingsActivity.33
            @Override // com.lancerx.launcher.SettingsActivity.SeekDone
            public void onValue(int i, boolean z) {
                Prefs.put(Prefs.NEON_SPEED, i);
                SettingsActivity.this.preview.setAnimating(true);
            }
        });
    }

    public void setNeon(int i) {
        Prefs.put(Prefs.NEON_COLOR, i);
        this.preview.setAnimating(true);
        Iterator<View> it = this.neonChips.iterator();
        while (it.hasNext()) {
            it.next().invalidate();
        }
    }

    private final class NeonChip extends View {
        final String name;
        private final Paint p;
        final int rgb;

        NeonChip(Context context, String str, int i) {
            super(context);
            this.p = new Paint(1);
            this.name = str;
            this.rgb = i;
            setOnClickListener(new View.OnClickListener() { // from class: com.lancerx.launcher.SettingsActivity.NeonChip.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    SettingsActivity.this.setNeon(NeonChip.this.rgb);
                }
            });
        }

        @Override // android.view.View
        protected void onDraw(Canvas canvas) {
            float width = getWidth();
            float height = getHeight();
            float min = (Math.min(width, 0.62f * height) / 2.0f) - SettingsActivity.this.u(3.0f);
            float f = width / 2.0f;
            float f2 = height * 0.36f;
            boolean z = (Prefs.geti(Prefs.NEON_COLOR, 1986815) & 16777215) == this.rgb;
            if (z) {
                this.p.setStyle(Paint.Style.STROKE);
                this.p.setStrokeWidth(SettingsActivity.this.u(3.0f));
                this.p.setColor(-1);
                canvas.drawCircle(f, f2, SettingsActivity.this.u(3.0f) + min, this.p);
            }
            this.p.setStyle(Paint.Style.FILL);
            this.p.setColor(855638016 | this.rgb);
            canvas.drawCircle(f, f2, SettingsActivity.this.u(2.0f) + min, this.p);
            this.p.setColor((-16777216) | this.rgb);
            canvas.drawCircle(f, f2, min * 0.8f, this.p);
            this.p.setColor(z ? -1 : SettingsActivity.SUB);
            this.p.setTextAlign(Paint.Align.CENTER);
            this.p.setTextSize(12.0f * SettingsActivity.this.k);
            canvas.drawText(this.name, f, height - SettingsActivity.this.u(4.0f), this.p);
        }
    }

    private void buildRotation() {
        LinearLayout section = section("Giro del auto");
        sub(section, "Puedes girarlo con el dedo en cualquier momento.");
        spinner(section, "Movimiento", new String[]{"Giro continuo 360°", "Balanceo en su lugar", "Solo al arrastrar (con inercia)", "Quieto"}, Prefs.geti(Prefs.ROT_MODE, 0), new SpinDone() { // from class: com.lancerx.launcher.SettingsActivity.34
            @Override // com.lancerx.launcher.SettingsActivity.SpinDone
            public void onPick(int i) {
                Prefs.put(Prefs.ROT_MODE, i);
                SettingsActivity.this.preview.setAnimating(true);
            }
        });
        spinner(section, "Calidad del auto", new String[]{"Automática (recomendada)", "Ultra: máxima nitidez y fluidez", "Alta", "Media", "Baja (equipos lentos)"}, Math.max(0, Math.min(4, Prefs.geti(Prefs.QUALITY, 0))), new SpinDone() { // from class: com.lancerx.launcher.SettingsActivity.35
            @Override // com.lancerx.launcher.SettingsActivity.SpinDone
            public void onPick(int i) {
                Prefs.put(Prefs.QUALITY, i);
                if (i == 0) {
                    Prefs.put(Prefs.AUTO_TIER, -1);
                }
                SettingsActivity.this.preview.applyColor();
                SettingsActivity.this.preview.setAnimating(true);
                if (SettingsActivity.this.qualityStatus != null) {
                    SettingsActivity.this.qualityStatus.setText("Ahora: " + CarView.qualityInfo);
                }
            }
        });
        this.qualityStatus = text("Ahora: " + CarView.qualityInfo, 13.0f, SUB, false);
        this.qualityStatus.setPadding(0, 0, 0, u(6.0f));
        section.addView(this.qualityStatus);
        sub(section, "En automática el launcher usa la mejor calidad que tu pantalla aguante y baja solo si algo le cuesta, para que el auto nunca desaparezca.");
        seek(section, "Una vuelta completa cada", 8, 90, Math.round(Prefs.getf(Prefs.SPIN_PERIOD, 20.0f)), new SeekFmt() { // from class: com.lancerx.launcher.SettingsActivity.36
            @Override // com.lancerx.launcher.SettingsActivity.SeekFmt
            public String fmt(int i) {
                return i + " s";
            }
        }, new SeekDone() { // from class: com.lancerx.launcher.SettingsActivity.37
            @Override // com.lancerx.launcher.SettingsActivity.SeekDone
            public void onValue(int i, boolean z) {
                Prefs.put(Prefs.SPIN_PERIOD, i);
            }
        });
    }

    private void buildRotationAdv() {
        LinearLayout section = section("Giro del auto: ajuste fino");
        seek(section, "Balanceo: ángulo", 0, 45, Math.round(Prefs.getf(Prefs.SWAY_AMP, 18.0f)), new SeekFmt() { // from class: com.lancerx.launcher.SettingsActivity.38
            @Override // com.lancerx.launcher.SettingsActivity.SeekFmt
            public String fmt(int i) {
                return "±" + i + "°";
            }
        }, new SeekDone() { // from class: com.lancerx.launcher.SettingsActivity.39
            @Override // com.lancerx.launcher.SettingsActivity.SeekDone
            public void onValue(int i, boolean z) {
                Prefs.put(Prefs.SWAY_AMP, i);
                SettingsActivity.this.preview.setAnimating(true);
            }
        });
        seek(section, "Balanceo: duración del ciclo", 4, 24, Math.round(Prefs.getf(Prefs.SWAY_PERIOD, 10.0f)), new SeekFmt() { // from class: com.lancerx.launcher.SettingsActivity.40
            @Override // com.lancerx.launcher.SettingsActivity.SeekFmt
            public String fmt(int i) {
                return i + " s";
            }
        }, new SeekDone() { // from class: com.lancerx.launcher.SettingsActivity.41
            @Override // com.lancerx.launcher.SettingsActivity.SeekDone
            public void onValue(int i, boolean z) {
                Prefs.put(Prefs.SWAY_PERIOD, i);
            }
        });
    }

    private void buildLights() {
        LinearLayout section = section("Luces: cómo detectarlas");
        sub(section, "Android no tiene una señal estándar para las luces del coche. Activa las fuentes que reaccionen en tu pantalla; enciende y apaga las luces mirando el diagnóstico de abajo para ver cuál cambia.");
        Runnable runnable = new Runnable() { // from class: com.lancerx.launcher.SettingsActivity.42
            @Override // java.lang.Runnable
            public void run() {
                if (SettingsActivity.this.mon != null) {
                    SettingsActivity.this.mon.reloadSources();
                }
            }
        };
        toggle(section, "Modo nocturno del sistema", Prefs.LS_NIGHT, true, runnable);
        toggle(section, "Brillo de pantalla (calibrar abajo)", Prefs.LS_BRIGHT, true, runnable);
        toggle(section, "Broadcasts personalizados", Prefs.LS_BCAST, true, runnable);
        toggle(section, "Clave de Settings del sistema", Prefs.LS_KEY, true, runnable);
        toggle(section, "Horario (noche)", Prefs.LS_TIME, false, runnable);
        sub(section, "Calibración de brillo — pon las luces del auto como se indica y pulsa el botón (guarda el brillo de Android y el backlight real de la pantalla):");
        button(section, "Guardar brillo actual como «luces ENCENDIDAS»", new Runnable() { // from class: com.lancerx.launcher.SettingsActivity.43
            @Override // java.lang.Runnable
            public void run() {
                SettingsActivity.this.mon.calibrate(true);
                SettingsActivity.this.toast("Guardado (luces encendidas)");
            }
        });
        button(section, "Guardar brillo actual como «luces APAGADAS»", new Runnable() { // from class: com.lancerx.launcher.SettingsActivity.44
            @Override // java.lang.Runnable
            public void run() {
                SettingsActivity.this.mon.calibrate(false);
                SettingsActivity.this.toast("Guardado (luces apagadas)");
            }
        });
        button(section, "Borrar calibración", new Runnable() { // from class: com.lancerx.launcher.SettingsActivity.45
            @Override // java.lang.Runnable
            public void run() {
                SettingsActivity.this.mon.clearCalibration();
                SettingsActivity.this.toast("Calibración borrada");
            }
        });
        TextView text = text("BUSCADOR DE LA SEÑAL — si nada de lo anterior reacciona", 13.0f, RED, true);
        text.setPadding(0, u(16.0f), 0, 0);
        section.addView(text);
        sub(section, "Compara TODO el sistema con las luces apagadas contra encendidas y te muestra qué valor cambió (ajustes, propiedades y backlight). 1) Con las luces del auto APAGADAS pulsa «Capturar». 2) Enciende las luces del auto, espera 2 s y pulsa «Comparar». 3) Elige el cambio que tenga sentido y pulsa «Usar».");
        this.probeStatus = text("", 13.0f, SUB, false);
        button(section, "1) Capturar con luces APAGADAS", new AnonymousClass46());
        button(section, "2) Comparar con luces ENCENDIDAS", new AnonymousClass47());
        section.addView(this.probeStatus);
        this.probeSpinnerHolder = new LinearLayout(this);
        this.probeSpinnerHolder.setOrientation(1);
        section.addView(this.probeSpinnerHolder);
        TextView text2 = text("Avanzado (si tu unidad envía un broadcast o escribe una clave en Settings)", 13.0f, SUB, false);
        text2.setPadding(0, u(14.0f), 0, 0);
        section.addView(text2);
        edit(section, "Acción(es) broadcast al ENCENDER luces (separadas por coma)", Prefs.ACT_ON, "ej. com.tuunidad.ILL_ON", 524289);
        edit(section, "Acción(es) broadcast al APAGAR luces", Prefs.ACT_OFF, "ej. com.tuunidad.ILL_OFF", 524289);
        edit(section, "Nombre de clave en Settings (System/Global/Secure)", Prefs.KEY_NAME, "ej. illumination", 524289);
        edit(section, "Valor de esa clave cuando las luces están encendidas", Prefs.KEY_ON, "ej. 1", 524289);
        edit(section, "Horario nocturno: minutos desde medianoche, encendido (1140 = 19:00)", "time_on_txt", "1140", 2);
        edit(section, "Horario nocturno: apagado (360 = 06:00)", "time_off_txt", "360", 2);
        button(section, "Aplicar fuentes avanzadas", new Runnable() { // from class: com.lancerx.launcher.SettingsActivity.48
            @Override // java.lang.Runnable
            public void run() {
                try {
                    Prefs.put(Prefs.TIME_ON, Integer.parseInt(Prefs.gets("time_on_txt", "1140").trim()));
                } catch (Exception e) {
                    Prefs.put(Prefs.TIME_ON, 1140);
                }
                try {
                    Prefs.put(Prefs.TIME_OFF, Integer.parseInt(Prefs.gets("time_off_txt", "360").trim()));
                } catch (Exception e2) {
                    Prefs.put(Prefs.TIME_OFF, CarRenderer.N);
                }
                SettingsActivity.this.mon.reloadSources();
                SettingsActivity.this.toast("Aplicado");
            }
        });
        button(section, "Probar luces (alternar)", new Runnable() { // from class: com.lancerx.launcher.SettingsActivity.49
            @Override // java.lang.Runnable
            public void run() {
                SettingsActivity.this.mon.toggleOverride();
            }
        });
        this.diag = text("", 13.0f, -4602668, false);
        this.diag.setTypeface(Typeface.MONOSPACE);
        this.diag.setPadding(u(10.0f), u(10.0f), u(10.0f), u(10.0f));
        this.diag.setBackgroundDrawable(rounded(-16381425, LINE, 10.0f));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = u(12.0f);
        section.addView(this.diag, layoutParams);
    }

    /* renamed from: com.lancerx.launcher.SettingsActivity$46, reason: invalid class name */
    class AnonymousClass46 implements Runnable {
        AnonymousClass46() {
        }

        @Override // java.lang.Runnable
        public void run() {
            SettingsActivity.this.probeStatus.setText("Capturando…");
            new Thread(new Runnable() { // from class: com.lancerx.launcher.SettingsActivity.46.1
                @Override // java.lang.Runnable
                public void run() {
                    final Map<String, String> snapshot = SysProbe.snapshot(SettingsActivity.this);
                    SettingsActivity.this.h.post(new Runnable() { // from class: com.lancerx.launcher.SettingsActivity.46.1.1
                        @Override // java.lang.Runnable
                        public void run() {
                            SettingsActivity.this.snapA = snapshot;
                            SettingsActivity.this.probeStatus.setText("Capturado (" + snapshot.size() + " valores). Ahora enciende las luces del auto y pulsa «Comparar».");
                        }
                    });
                }
            }).start();
        }
    }

    /* renamed from: com.lancerx.launcher.SettingsActivity$47, reason: invalid class name */
    class AnonymousClass47 implements Runnable {
        AnonymousClass47() {
        }

        @Override // java.lang.Runnable
        public void run() {
            if (SettingsActivity.this.snapA == null) {
                SettingsActivity.this.toast("Primero captura con las luces apagadas");
            } else {
                SettingsActivity.this.probeStatus.setText("Comparando…");
                new Thread(new Runnable() { // from class: com.lancerx.launcher.SettingsActivity.47.1
                    @Override // java.lang.Runnable
                    public void run() {
                        final List<SysProbe.Change> diff = SysProbe.diff(SettingsActivity.this.snapA, SysProbe.snapshot(SettingsActivity.this));
                        SettingsActivity.this.h.post(new Runnable() { // from class: com.lancerx.launcher.SettingsActivity.47.1.1
                            @Override // java.lang.Runnable
                            public void run() {
                                SettingsActivity.this.showChanges(diff);
                            }
                        });
                    }
                }).start();
            }
        }
    }

    public void showChanges(List<SysProbe.Change> list) {
        this.changes = list;
        this.probeSpinnerHolder.removeAllViews();
        if (list.isEmpty()) {
            this.probeStatus.setText("No cambió nada detectable. Esta unidad no expone esa señal a las apps; usa «Tocar el auto» o el horario.");
            return;
        }
        this.probeStatus.setText("Cambios encontrados (" + list.size() + "). Los primeros son los más probables (brillo, luces, nocturno):");
        String[] strArr = new String[list.size()];
        for (int i = 0; i < strArr.length; i++) {
            strArr[i] = list.get(i).toString();
        }
        this.pickedChange = 0;
        spinner(this.probeSpinnerHolder, "Cambio a usar como señal de «luces encendidas»", strArr, 0, new SpinDone() { // from class: com.lancerx.launcher.SettingsActivity.50
            @Override // com.lancerx.launcher.SettingsActivity.SpinDone
            public void onPick(int i2) {
                SettingsActivity.this.pickedChange = i2;
            }
        });
        button(this.probeSpinnerHolder, "Usar este cambio como señal", new Runnable() { // from class: com.lancerx.launcher.SettingsActivity.51
            @Override // java.lang.Runnable
            public void run() {
                SysProbe.Change change = (SysProbe.Change) SettingsActivity.this.changes.get(SettingsActivity.this.pickedChange);
                Prefs.put(Prefs.KEY_NAME, change.monitorKey());
                Prefs.put(Prefs.KEY_ON, change.to);
                Prefs.put(Prefs.LS_KEY, true);
                SettingsActivity.this.mon.reloadSources();
                SettingsActivity.this.toast("Listo: «" + change.monitorKey() + "» = " + change.to + " enciende las luces");
            }
        });
    }

    private void loadBondedDevices() {
        try {
            Iterator<BluetoothDevice> it = BluetoothAdapter.getDefaultAdapter().getBondedDevices().iterator();
            while (it.hasNext()) {
                addDev(it.next());
            }
        } catch (Throwable th) {
        }
    }

    public void addDev(BluetoothDevice bluetoothDevice) {
        Iterator<BluetoothDevice> it = this.btDevs.iterator();
        while (it.hasNext()) {
            if (it.next().getAddress().equals(bluetoothDevice.getAddress())) {
                return;
            }
        }
        this.btDevs.add(bluetoothDevice);
    }

    public static boolean looksLikeObd(BluetoothDevice bluetoothDevice) {
        String lowerCase = bluetoothDevice.getName() == null ? "" : bluetoothDevice.getName().toLowerCase(Locale.US);
        return lowerCase.contains("obd") || lowerCase.contains("elm") || lowerCase.contains("scan") || lowerCase.contains("steren") || lowerCase.contains("v-link") || lowerCase.contains("vgate") || lowerCase.contains("vlink") || lowerCase.contains("konnwei") || lowerCase.contains("torque") || lowerCase.contains("carista") || lowerCase.contains("ios-vlink");
    }

    public void rebuildObdList() {
        this.obdListHolder.removeAllViews();
        Collections.sort(this.btDevs, new Comparator<BluetoothDevice>() { // from class: com.lancerx.launcher.SettingsActivity.52
            @Override // java.util.Comparator
            public int compare(BluetoothDevice bluetoothDevice, BluetoothDevice bluetoothDevice2) {
                int i = SettingsActivity.looksLikeObd(bluetoothDevice) ? 0 : 1;
                int i2 = SettingsActivity.looksLikeObd(bluetoothDevice2) ? 0 : 1;
                return i != i2 ? i - i2 : String.valueOf(bluetoothDevice.getName()).compareToIgnoreCase(String.valueOf(bluetoothDevice2.getName()));
            }
        });
        ArrayList arrayList = new ArrayList();
        arrayList.add("— elegir adaptador (" + this.btDevs.size() + " encontrados) —");
        String sVar = Prefs.gets(Prefs.OBD_MAC, "");
        int i = 0;
        for (int i2 = 0; i2 < this.btDevs.size(); i2++) {
            BluetoothDevice bluetoothDevice = this.btDevs.get(i2);
            arrayList.add((looksLikeObd(bluetoothDevice) ? "★ " : "") + (bluetoothDevice.getName() == null ? "(sin nombre)" : bluetoothDevice.getName()) + "  " + bluetoothDevice.getAddress() + (bluetoothDevice.getBondState() == 12 ? "  ✓ emparejado" : ""));
            if (bluetoothDevice.getAddress().equalsIgnoreCase(sVar)) {
                i = i2 + 1;
            }
        }
        spinner(this.obdListHolder, "Adaptador (★ = parece un escáner OBD)", (String[]) arrayList.toArray(new String[0]), i, new SpinDone() { // from class: com.lancerx.launcher.SettingsActivity.53
            @Override // com.lancerx.launcher.SettingsActivity.SpinDone
            public void onPick(int i3) {
                if (i3 == 0) {
                    SettingsActivity.this.pickedDev = null;
                    return;
                }
                SettingsActivity.this.pickedDev = (BluetoothDevice) SettingsActivity.this.btDevs.get(i3 - 1);
                Prefs.put(Prefs.OBD_MAC, SettingsActivity.this.pickedDev.getAddress());
                if (SettingsActivity.this.obdMacEdit != null) {
                    SettingsActivity.this.obdMacEdit.setText(SettingsActivity.this.pickedDev.getAddress());
                }
                Telemetry.startObd();
            }
        });
    }

    private void buildData() {
        LinearLayout section = section("Velocímetro y datos");
        final int[] iArr = {180, HomeView.HIT_SWIPE_LEFT, ObdData.HN, 260, 300};
        String[] strArr = new String[iArr.length];
        int i = 2;
        for (int i2 = 0; i2 < iArr.length; i2++) {
            strArr[i2] = iArr[i2] + " km/h";
            if (iArr[i2] == Prefs.geti(Prefs.SPEED_MAX, ObdData.HN)) {
                i = i2;
            }
        }
        spinner(section, "Escala máxima del velocímetro", strArr, i, new SpinDone() { // from class: com.lancerx.launcher.SettingsActivity.54
            @Override // com.lancerx.launcher.SettingsActivity.SpinDone
            public void onPick(int i3) {
                Prefs.put(Prefs.SPEED_MAX, iArr[i3]);
            }
        });
        toggle(section, "Mostrar marcha/modo (D · SPORT) — solo decorativo", Prefs.SHOW_MODE, true, null);
        toggle(section, "Modo demostración (datos de ejemplo del diseño)", Prefs.DEMO, false, null);
        this.gpsStatus = text("", 13.0f, SUB, false);
        this.gpsStatus.setPadding(0, u(8.0f), 0, 0);
        section.addView(this.gpsStatus);
        button(section, "Reiniciar distancia / consumo del viaje", new Runnable() { // from class: com.lancerx.launcher.SettingsActivity.55
            @Override // java.lang.Runnable
            public void run() {
                Telemetry.resetTrip();
                SettingsActivity.this.toast("Viaje reiniciado");
            }
        });
    }

    private void buildObdAdv() {
        LinearLayout section = section("OBD-II: conexión y diagnóstico");
        this.obdCard = section;
        sub(section, "El Steren SCAN-010 y casi todos los ELM327 son Bluetooth clásico. Aquí puedes buscarlo y emparejarlo sin usar la pantalla de Bluetooth de Android (PIN 1234 o 0000, se prueban solos). Pon antes el escáner en el puerto OBD del auto con la llave en contacto.");
        Runnable runnable = new Runnable() { // from class: com.lancerx.launcher.SettingsActivity.56
            @Override // java.lang.Runnable
            public void run() {
                Telemetry.startObd();
            }
        };
        this.btInfo = text("", 13.0f, -4602668, false);
        this.btInfo.setPadding(0, u(6.0f), 0, u(2.0f));
        section.addView(this.btInfo);
        button(section, "Encender Bluetooth de Android", new Runnable() { // from class: com.lancerx.launcher.SettingsActivity.57
            @Override // java.lang.Runnable
            public void run() {
                try {
                    BluetoothAdapter defaultAdapter = BluetoothAdapter.getDefaultAdapter();
                    if (defaultAdapter != null) {
                        defaultAdapter.enable();
                    }
                    SettingsActivity.this.toast(defaultAdapter == null ? "Esta unidad no expone Bluetooth de Android" : "Encendiendo Bluetooth…");
                } catch (Throwable th) {
                    SettingsActivity.this.toast("No se pudo encender: " + th.getMessage());
                }
            }
        });
        button(section, "Buscar adaptadores cercanos (≈12 s)", new Runnable() { // from class: com.lancerx.launcher.SettingsActivity.58
            @Override // java.lang.Runnable
            public void run() {
                if (Build.VERSION.SDK_INT < 23 || Telemetry.hasLocationPermission()) {
                    SettingsActivity.this.btStatus.setText("Buscando… (el escáner debe estar enchufado y con la llave en contacto)");
                    if (!SettingsActivity.this.pair.startDiscovery()) {
                        SettingsActivity.this.btStatus.setText("No se pudo iniciar la búsqueda: ¿Bluetooth apagado o ubicación del sistema desactivada?");
                        return;
                    }
                    return;
                }
                SettingsActivity.this.requestPermissions(new String[]{"android.permission.ACCESS_FINE_LOCATION", "android.permission.ACCESS_COARSE_LOCATION"}, 6);
                SettingsActivity.this.toast("Da permiso de ubicación (Android lo exige para buscar) y vuelve a pulsar");
            }
        });
        this.obdListHolder = new LinearLayout(this);
        this.obdListHolder.setOrientation(1);
        section.addView(this.obdListHolder);
        this.btStatus = text("", 13.0f, SUB, false);
        this.btStatus.setPadding(0, u(4.0f), 0, u(2.0f));
        section.addView(this.btStatus);
        loadBondedDevices();
        rebuildObdList();
        button(section, "Emparejar con el adaptador elegido", new Runnable() { // from class: com.lancerx.launcher.SettingsActivity.59
            @Override // java.lang.Runnable
            public void run() {
                if (SettingsActivity.this.pickedDev == null) {
                    SettingsActivity.this.toast("Elige un adaptador de la lista (o búscalo primero)");
                } else {
                    SettingsActivity.this.pair.pair(SettingsActivity.this.pickedDev);
                }
            }
        });
        this.obdMacEdit = edit(section, "…o escribe la MAC a mano (está en la etiqueta del escáner o en los datos del dispositivo en tu teléfono)", Prefs.OBD_MAC, "AA:BB:CC:DD:EE:FF", 528385);
        button(section, "Usar esta MAC y conectar", runnable);
        button(section, "Probar conexión (diagnóstico)", new AnonymousClass60());
        this.obdTest = text("", 13.0f, -4602668, false);
        this.obdTest.setTypeface(Typeface.MONOSPACE);
        this.obdTest.setPadding(u(10.0f), u(10.0f), u(10.0f), u(10.0f));
        this.obdTest.setBackgroundDrawable(rounded(-16381425, LINE, 10.0f));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = u(8.0f);
        section.addView(this.obdTest, layoutParams);
        this.obdStatus = text("", 13.0f, SUB, false);
        this.obdStatus.setPadding(0, u(6.0f), 0, 0);
        section.addView(this.obdStatus);
    }

    /* renamed from: com.lancerx.launcher.SettingsActivity$60, reason: invalid class name */
    class AnonymousClass60 implements Runnable {
        AnonymousClass60() {
        }

        @Override // java.lang.Runnable
        public void run() {
            final String trim = Prefs.gets(Prefs.OBD_MAC, "").trim();
            if (trim.length() == 0) {
                SettingsActivity.this.toast("Elige un adaptador o escribe la MAC");
                return;
            }
            SettingsActivity.this.obdTest.setText("Probando… (hasta 30 s)");
            Telemetry.stopObd();
            new Thread(new Runnable() { // from class: com.lancerx.launcher.SettingsActivity.60.1
                @Override // java.lang.Runnable
                public void run() {
                    final String selfTest = ObdClient.selfTest(trim);
                    SettingsActivity.this.h.post(new Runnable() { // from class: com.lancerx.launcher.SettingsActivity.60.1.1
                        @Override // java.lang.Runnable
                        public void run() {
                            SettingsActivity.this.obdTest.setText(selfTest);
                            Telemetry.startObd();
                        }
                    });
                }
            }).start();
        }
    }

    private void buildWeather() {
        LinearLayout section = section("Clima");
        sub(section, "Por defecto usa tu ubicación GPS. Activa «ciudad manual» si la unidad no tiene GPS.");
        toggle(section, "Usar ciudad manual", Prefs.W_MANUAL, false, new Runnable() { // from class: com.lancerx.launcher.SettingsActivity.61
            @Override // java.lang.Runnable
            public void run() {
                Weather.updatedAt = 0L;
            }
        });
        this.weatherStatus = text("", 13.0f, -4602668, false);
        this.weatherStatus.setTypeface(Typeface.MONOSPACE);
        this.weatherStatus.setPadding(u(10.0f), u(10.0f), u(10.0f), u(10.0f));
        this.weatherStatus.setBackgroundDrawable(rounded(-16381425, LINE, 10.0f));
        section.addView(this.weatherStatus);
        button(section, "Probar el clima ahora", new Runnable() { // from class: com.lancerx.launcher.SettingsActivity.62
            @Override // java.lang.Runnable
            public void run() {
                Weather.status = "Consultando…";
                Weather.updatedAt = 0L;
                Weather.refresh(SettingsActivity.this, null);
            }
        });
    }

    private void buildSystem() {
        LinearLayout section = section("Música (cualquier reproductor)");
        sub(section, "Lee canción y portada de cualquier app: por sesión de medios, por notificación o por los avisos clásicos de reproductores. Para portadas y apps modernas necesita «acceso a notificaciones».");
        this.mediaStatus = text("", 13.0f, -4602668, false);
        this.mediaStatus.setTypeface(Typeface.MONOSPACE);
        this.mediaStatus.setPadding(u(10.0f), u(10.0f), u(10.0f), u(10.0f));
        this.mediaStatus.setBackgroundDrawable(rounded(-16381425, LINE, 10.0f));
        section.addView(this.mediaStatus);
        button(section, "Activar acceso a notificaciones", new Runnable() { // from class: com.lancerx.launcher.SettingsActivity.63
            @Override // java.lang.Runnable
            public void run() {
                Intent intent = new Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS");
                if (SettingsActivity.this.getPackageManager().resolveActivity(intent, 0) == null) {
                    SettingsActivity.this.toast("Esta unidad no tiene esa pantalla: usa el comando ADB de abajo");
                } else {
                    SettingsActivity.this.startActivity(intent);
                }
            }
        });
        button(section, "Activar automáticamente (si ya diste el permiso por ADB)", new Runnable() { // from class: com.lancerx.launcher.SettingsActivity.64
            @Override // java.lang.Runnable
            public void run() {
                boolean tryEnableListener = MediaHelper.tryEnableListener(SettingsActivity.this);
                MediaHelper.retry();
                SettingsActivity.this.toast(tryEnableListener ? "Acceso activado" : "Falta el permiso: ejecuta el comando ADB de abajo");
            }
        });
        TextView text = text("Si la unidad no muestra la pantalla de notificaciones, conecta la USB a una PC y ejecuta UNO de estos (sin root):\n\nadb shell settings put secure enabled_notification_listeners com.lancerx.launcher/com.lancerx.launcher.MediaListenerService\n\no bien:\nadb shell pm grant com.lancerx.launcher android.permission.WRITE_SECURE_SETTINGS\n(y luego pulsa «Activar automáticamente»)", 12.0f, SUB, false);
        text.setTypeface(Typeface.MONOSPACE);
        text.setPadding(0, u(8.0f), 0, 0);
        section.addView(text);
        edit(section, "Acciones de broadcast de TU reproductor (opcional, separadas por coma)", Prefs.MUSIC_ACTIONS, "ej. com.tureproductor.metachanged", 524289);
        button(section, "Aplicar acciones", new Runnable() { // from class: com.lancerx.launcher.SettingsActivity.65
            @Override // java.lang.Runnable
            public void run() {
                MediaHelper.reloadActions();
                SettingsActivity.this.toast("Aplicado");
            }
        });
        sub(section, "Si tu reproductor de fábrica sigue sin mostrarse, abre una canción y mira «Último broadcast de música» arriba: ese nombre se pega en el campo de acciones.");
        LinearLayout section2 = section("Sistema");
        button(section2, "Restablecer accesos de la barra inferior", new Runnable() { // from class: com.lancerx.launcher.SettingsActivity.66
            @Override // java.lang.Runnable
            public void run() {
                for (int i = 0; i < 7; i++) {
                    Prefs.put(Prefs.DOCK + i, "");
                }
                SettingsActivity.this.toast("Accesos restablecidos");
            }
        });
        button(section2, "Ajustes de Android", new Runnable() { // from class: com.lancerx.launcher.SettingsActivity.67
            @Override // java.lang.Runnable
            public void run() {
                try {
                    SettingsActivity.this.startActivity(new Intent("android.settings.SETTINGS"));
                } catch (Throwable th) {
                }
            }
        });
        TextView text2 = text("Evo X Launcher 3.9\nModelo 3D: «2015 Mitsubishi Lancer Evolution X» por OUTPISTON (sketchfab.com/outpiston), licencia CC BY-NC-SA 4.0 — solo uso no comercial.", 12.0f, SUB, false);
        text2.setPadding(0, u(12.0f), 0, 0);
        section2.addView(text2);
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        Telemetry.start(this);
        MediaHelper.start(this, new Runnable() { // from class: com.lancerx.launcher.SettingsActivity.69
            @Override // java.lang.Runnable
            public void run() {
            }
        });
        MediaHelper.retry();
        this.mon.start();
        this.mon.reloadSources();
        if (this.pair == null) {
            this.pair = new BtPair(this, new BtPair.Listener() { // from class: com.lancerx.launcher.SettingsActivity.70
                @Override // com.lancerx.launcher.BtPair.Listener
                public void onFound(BluetoothDevice bluetoothDevice) {
                    SettingsActivity.this.addDev(bluetoothDevice);
                    SettingsActivity.this.rebuildObdList();
                }

                @Override // com.lancerx.launcher.BtPair.Listener
                public void onDiscoveryFinished() {
                    SettingsActivity.this.btStatus.setText("Búsqueda terminada: " + SettingsActivity.this.btDevs.size() + " dispositivos. Elige el escáner (★) y pulsa «Emparejar».");
                }

                @Override // com.lancerx.launcher.BtPair.Listener
                public void onBondChanged(BluetoothDevice bluetoothDevice, int i) {
                    SettingsActivity.this.rebuildObdList();
                }

                @Override // com.lancerx.launcher.BtPair.Listener
                public void onMessage(String str) {
                    SettingsActivity.this.btStatus.setText(str);
                }
            });
        }
        this.pair.register();
        this.preview.applyColor();
        this.preview.setAnimating(true);
        this.refresh.run();
    }

    @Override // android.app.Activity
    protected void onPause() {
        super.onPause();
        this.h.removeCallbacks(this.refresh);
        this.preview.setAnimating(false);
        this.mon.stop();
        if (this.pair != null) {
            this.pair.unregister();
        }
    }

    @Override // android.app.Activity
    public void onRequestPermissionsResult(int i, String[] strArr, int[] iArr) {
        Telemetry.startGps();
    }
}
