package com.example.listadetarefas

import android.content.Context
import android.content.Intent
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var audioManager: AudioManager
    private lateinit var audioHelper: AudioHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 🔹 Referência ao contexto da activity
        val context = this

        // 🔹 Referência ao botão
        val btnAdd = findViewById<Button>(R.id.btnAdd)

        btnAdd.setOnClickListener {
            // 🔊 Toca o som ao clicar no botão
            tocarAlerta()
            Toast.makeText(context, "Botão Adicionar clicado!", Toast.LENGTH_SHORT).show()
        }

        // 🔹 Inicialização do controle de áudio
        audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        audioHelper = AudioHelper(this)

        // 🔹 Registro do callback para detectar dispositivos de áudio
        audioManager.registerAudioDeviceCallback(object : AudioDeviceCallback() {
            override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>?) {
                super.onAudioDevicesAdded(addedDevices)
                if (audioHelper.audioOutputAvailable(AudioDeviceInfo.TYPE_BLUETOOTH_A2DP)) {
                    Toast.makeText(
                        context,
                        "🎧 Fone Bluetooth conectado!",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>?) {
                super.onAudioDevicesRemoved(removedDevices)
                if (!audioHelper.audioOutputAvailable(AudioDeviceInfo.TYPE_BLUETOOTH_A2DP)) {
                    // 🔊 Toca alerta sonoro quando o fone é desconectado
                    tocarAlerta()

                    Toast.makeText(
                        context,
                        "❌ Fone Bluetooth desconectado!",
                        Toast.LENGTH_SHORT
                    ).show()

                    // 🔹 Abre automaticamente as configurações Bluetooth
                    abrirConfiguracoesBluetooth()
                }
            }
        }, null)
    }

    // 🔹 Função para abrir as configurações do Bluetooth
    private fun abrirConfiguracoesBluetooth() {
        val intent = Intent(Settings.ACTION_BLUETOOTH_SETTINGS)
        startActivity(intent)
    }

    // 🔊 Função utilitária para tocar o som de alerta (R.raw.alerta)
    private fun tocarAlerta() {
        try {
            val player = MediaPlayer.create(this, R.raw.alerta)
            player?.let {
                it.setOnCompletionListener { mp -> mp.release() }
                it.start()
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Erro ao tocar alerta: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}
