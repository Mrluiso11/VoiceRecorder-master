package com.laabbb.voicerecorder;

import android.Manifest;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Chronometer;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.airbnb.lottie.LottieAnimationView;
import com.laabbb.voicerecorder.Clases.audiorecorder;
import com.laabbb.voicerecorder.Clases.recordings;

public class MainActivity extends AppCompatActivity {

    private static final int REQUEST_PERMISSION_CODE = 1;

    Toolbar toolbar;
    LottieAnimationView chk1;
    boolean bchk1 = false;
    Chronometer chronometro;
    ImageButton btn_stop1, btn_recorders;
    TextView txtindicacion;
    audiorecorder audioRecorder;

    private ProgressBar recorderProgressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Verificar y solicitar permisos si no están concedidos
        if (!checkPermissions()) {
            requestPermissions();
        }

        // Referencias a los componentes de la interfaz
        toolbar = findViewById(R.id.toolbar);
        chk1 = findViewById(R.id.chk1);
        chronometro = findViewById(R.id.chronometro);
        btn_stop1 = findViewById(R.id.btn_stop1);
        btn_recorders = findViewById(R.id.btn_recorders);
        txtindicacion = findViewById(R.id.txtindicacion);
        recorderProgressBar = findViewById(R.id.recorderprogressbar);

        // Inicializar la clase de grabación
        audioRecorder = new audiorecorder(this);

        // Configurar el listener para el botón de detener
        btn_stop1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                bchk1 = false;
                // Detener y restablecer el cronómetro
                chronometro.stop();
                chronometro.setBase(SystemClock.elapsedRealtime());
                txtindicacion.setText(R.string.texto1);
                btn_stop1.setImageResource(R.drawable.stopbutton1);
                chk1.loop(false);
                audioRecorder.stopRecording();
                // Restablecer el ProgressBar al estado inicial
                recorderProgressBar.setProgress(0);
                Log.d("BOTON GRABAR", String.valueOf(bchk1));
            }
        });

        // Configurar el listener para el botón de grabación
        btn_recorders.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Abrir la actividad de grabaciones al presionar el botón
                Intent intent = new Intent(MainActivity.this, recordings.class);
                startActivity(intent);
            }
        });

        // Configurar el listener para el botón de chequeo 1
        chk1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (!bchk1) {
                    // Iniciar la animación y el cronómetro cuando se presiona el botón de chequeo
                    chk1.setMinFrame(0);
                    chk1.loop(true);
                    chk1.setSpeed(2f);
                    chk1.playAnimation();
                    bchk1 = true;
                    chronometro.start();
                    txtindicacion.setText(R.string.texto2);
                    // Cambiar el icono del botón a otro recurso de imagen
                    btn_stop1.setImageResource(R.drawable.stopbutton2);
                    audioRecorder.startRecording();
                    // Establecer el listener para actualizar el ProgressBar
                    audioRecorder.setOnAmplitudeChangeListener(new audiorecorder.OnAmplitudeChangeListener() {
                        @Override
                        public void onAmplitudeChange(final int amplitude) {
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    // Actualizar el ProgressBar con la amplitud recibida
                                    updateProgressBar(amplitude);
                                }
                            });
                        }
                    });
                } else {
                    // Detener la animación y el cronómetro cuando se presiona nuevamente el botón de chequeo
                    chk1.loop(false);
                    bchk1 = false;
                    chronometro.stop();
                    txtindicacion.setText(R.string.texto3);
                    audioRecorder.stopRecording();
                }
            }
        });

        // Configurar la barra de herramientas como action bar
        setSupportActionBar(toolbar);
    }


    // Método para actualizar el ProgressBar con la amplitud recibida
    private void updateProgressBar(int amplitude) {
        // Escalar la amplitud a un rango de 0 a 100 para el ProgressBar
        int maxAmplitude = 32767; // Valor máximo que puede retornar getMaxAmplitude()
        int scaledAmplitude = (int) (amplitude / (float) maxAmplitude * 100);
        recorderProgressBar.setProgress(scaledAmplitude);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflar el menú de opciones de la barra de herramientas
        getMenuInflater().inflate(R.menu.menugaudio, menu);
        return super.onCreateOptionsMenu(menu);
    }


    //boton salir
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        // Manejar las acciones de los ítems del menú
        if (item.getItemId() == R.id.btn_salir) {
            AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
            builder.setTitle("Confirmar Salida");
            builder.setMessage("¿Desea salir de la aplicación?");

            builder.setPositiveButton("Sí", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialogInterface, int i) {
                    finishAffinity();
                }
            });

            builder.setNegativeButton("No", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialogInterface, int i) {
                    Toast.makeText(MainActivity.this, "Salida cancelada", Toast.LENGTH_SHORT).show();
                }
            });

            AlertDialog dialog = builder.create();
            dialog.show();

            return true;

        }
        return super.onOptionsItemSelected(item);
    }

    // Método para verificar permisos
    private boolean checkPermissions() {
        int resultAudio = ContextCompat.checkSelfPermission(getApplicationContext(), Manifest.permission.RECORD_AUDIO);
        int resultWriteStorage = ContextCompat.checkSelfPermission(getApplicationContext(), Manifest.permission.WRITE_EXTERNAL_STORAGE);
        int resultReadStorage = ContextCompat.checkSelfPermission(getApplicationContext(), Manifest.permission.READ_EXTERNAL_STORAGE);

        // Permisos para Android 13+
        int resultReadMediaImages = ContextCompat.checkSelfPermission(getApplicationContext(), Manifest.permission.READ_MEDIA_IMAGES);
        int resultReadMediaVideo = ContextCompat.checkSelfPermission(getApplicationContext(), Manifest.permission.READ_MEDIA_VIDEO);
        int resultReadMediaAudio = ContextCompat.checkSelfPermission(getApplicationContext(), Manifest.permission.READ_MEDIA_AUDIO);

        // Comprobar permisos adicionales según la versión del SDK
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return resultAudio == PackageManager.PERMISSION_GRANTED &&
                    resultWriteStorage == PackageManager.PERMISSION_GRANTED &&
                    resultReadStorage == PackageManager.PERMISSION_GRANTED &&
                    resultReadMediaImages == PackageManager.PERMISSION_GRANTED &&
                    resultReadMediaVideo == PackageManager.PERMISSION_GRANTED &&
                    resultReadMediaAudio == PackageManager.PERMISSION_GRANTED;
        } else {
            return resultAudio == PackageManager.PERMISSION_GRANTED &&
                    resultWriteStorage == PackageManager.PERMISSION_GRANTED &&
                    resultReadStorage == PackageManager.PERMISSION_GRANTED;
        }
    }

    // Método para solicitar permisos
    private void requestPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.requestPermissions(this, new String[]{
                    Manifest.permission.RECORD_AUDIO,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE,
                    Manifest.permission.READ_EXTERNAL_STORAGE,
                    Manifest.permission.READ_MEDIA_IMAGES,
                    Manifest.permission.READ_MEDIA_VIDEO,
                    Manifest.permission.READ_MEDIA_AUDIO
            }, REQUEST_PERMISSION_CODE);
        } else {
            ActivityCompat.requestPermissions(this, new String[]{
                    Manifest.permission.RECORD_AUDIO,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE,
                    Manifest.permission.READ_EXTERNAL_STORAGE
            }, REQUEST_PERMISSION_CODE);
        }
    }


    // Método para manejar el resultado de la solicitud de permisos
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_PERMISSION_CODE) {
            if (grantResults.length > 0) {
                boolean audioAccepted = grantResults[0] == PackageManager.PERMISSION_GRANTED;
                boolean writeStorageAccepted = grantResults[1] == PackageManager.PERMISSION_GRANTED;
                boolean readStorageAccepted = grantResults[2] == PackageManager.PERMISSION_GRANTED;

                if (audioAccepted && writeStorageAccepted && readStorageAccepted) {
                    Toast.makeText(this, "Permission Granted", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(this, "Permission Denied", Toast.LENGTH_LONG).show();
                    // Solicitar permisos nuevamente si es necesario
                    if (shouldShowRequestPermissionRationale(Manifest.permission.RECORD_AUDIO)) {
                        requestPermissions();
                    }
                }
            }
        }
    }
}
