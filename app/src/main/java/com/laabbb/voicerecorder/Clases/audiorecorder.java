package com.laabbb.voicerecorder.Clases;

import android.content.Context;
import android.media.MediaRecorder;
import android.util.Log;

import java.io.File;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicBoolean;

public class audiorecorder {

    private static final String LOG_TAG = "AudioRecorder";
    private MediaRecorder mediaRecorder; // Objeto MediaRecorder para la grabación de audio
    private String outputFile; // Ruta del archivo de salida de la grabación
    private AtomicBoolean isRecording = new AtomicBoolean(false); // Estado de la grabación (atómico para sincronización)
    private OnAmplitudeChangeListener amplitudeChangeListener; // Listener para cambios de amplitud

    // Constructor para inicializar y configurar la ruta del archivo de salida para las grabaciones
    public audiorecorder(Context context) {
        // Obtener el directorio de archivos externos de la aplicación
        File directory = context.getExternalFilesDir(null);
        if (directory != null) {
            // Crear un directorio para las grabaciones si no existe
            File recordingsDir = new File(directory.getAbsolutePath() + "/VoiceRecordings");
            if (!recordingsDir.exists()) {
                // Crear directorios anidados si es necesario
                if (!recordingsDir.mkdirs()) {
                    Log.e(LOG_TAG, "Failed to create directory");
                }
            }
            // Establecer la ruta del archivo de salida dentro del nuevo directorio
            outputFile = new File(recordingsDir, "Grabación-"+System.currentTimeMillis()+".mp3").getAbsolutePath();

        } else {
            // Registrar un error si el directorio externo es nulo
            Log.e(LOG_TAG, "External files directory is null");
        }
    }

    // Método para comenzar la grabación de audio
    public void startRecording() {
        if (!isRecording.get()) { // Verificar si ya se está grabando
            try {
                // Configurar y comenzar MediaRecorder para la grabación
                mediaRecorder = new MediaRecorder();
                mediaRecorder.setAudioSource(MediaRecorder.AudioSource.MIC); // Fuente de audio: micrófono
                mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4); // Formato de salida: MPEG-4
                mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC); // Codificador de audio: AAC
                mediaRecorder.setOutputFile(outputFile); // Establecer archivo de salida

                mediaRecorder.prepare(); // Preparar el MediaRecorder para la grabación
                mediaRecorder.start(); // Comenzar la grabación
                isRecording.set(true); // Actualizar el estado de grabación
                Log.d(LOG_TAG, "Recording started..."); // Registrar mensaje de inicio de grabación

                startAmplitudeListener(); // Iniciar el listener de amplitud para monitorear la grabación
            } catch (IOException | IllegalStateException e) {
                // Capturar y registrar errores si falla prepare() o start()
                Log.e(LOG_TAG, "Failed to start recording: " + e.getMessage());
                releaseMediaRecorder(); // Liberar recursos de MediaRecorder en caso de error
            }
        } else {
            Log.d(LOG_TAG, "startRecording() called, but recorder is already recording.");
            // Registrar mensaje si se intenta iniciar la grabación cuando ya está en curso
        }
    }


    // Método para detener la grabación de audio
    public void stopRecording() {
        if (isRecording.get()) { // Verificar si se está grabando
            try {
                mediaRecorder.stop(); // Detener la grabación
                releaseMediaRecorder(); // Liberar recursos del MediaRecorder
                Log.d(LOG_TAG, "Recording stopped. File saved: " + outputFile); // Registrar mensaje de fin de grabación
            } catch (IllegalStateException e) {
                Log.e(LOG_TAG, "Failed to stop recording: " + e.getMessage());
                // Capturar y registrar error si falla stop()
            }
        } else {
            Log.d(LOG_TAG, "stopRecording() called, but recorder was not recording.");
            // Registrar mensaje si se intenta detener la grabación cuando no está en curso
        }
    }

    // Método para liberar recursos de MediaRecorder de manera segura
    private void releaseMediaRecorder() {
        if (mediaRecorder != null) {
            mediaRecorder.release(); // Liberar MediaRecorder
            mediaRecorder = null; // Establecer MediaRecorder a nulo
            isRecording.set(false); // Actualizar estado de grabación
            stopAmplitudeListener(); // Detener el listener de amplitud
        }
    }

    // Método para iniciar el listener de amplitud en un hilo separado
    private void startAmplitudeListener() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                while (isRecording.get()) { // Mientras se esté grabando
                    if (mediaRecorder != null) {
                        try {
                            int amplitude = mediaRecorder.getMaxAmplitude(); // Obtener la amplitud máxima
                            if (amplitude > 0 && amplitudeChangeListener != null) {
                                amplitudeChangeListener.onAmplitudeChange(amplitude); // Notificar al listener de cambios de amplitud
                            }
                        } catch (IllegalStateException e) {
                            Log.e(LOG_TAG, "Failed to get amplitude: " + e.getMessage());
                        }
                    }
                    try {
                        Thread.sleep(100); // Esperar 100 milisegundos antes de la próxima verificación
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
            }
        }).start(); // Iniciar el hilo para el listener de amplitud
    }

    // Método para detener el listener de amplitud (no es necesario detener explícitamente)
    private void stopAmplitudeListener() {
        // No es necesario implementar detención explícita, se detendrá automáticamente cuando 'isRecording' sea false
    }

    // Interfaz para escuchar cambios de amplitud
    public interface OnAmplitudeChangeListener {
        void onAmplitudeChange(int amplitude);
    }

    // Método para establecer el listener de cambios de amplitud
    public void setOnAmplitudeChangeListener(OnAmplitudeChangeListener listener) {
        this.amplitudeChangeListener = listener;
    }
}
