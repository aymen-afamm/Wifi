package com.example.acceeswifi
// Remplacez 'com.example.votre_projet' par le nom de votre package

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var statusTextView: TextView
    private lateinit var connectivityManager: ConnectivityManager
    private lateinit var networkCallback: ConnectivityManager.NetworkCallback

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialisation de la TextView en utilisant son ID
        statusTextView = findViewById(R.id.status_text)

        // Obtenir le service de connectivité
        connectivityManager = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        setupNetworkCallback()
    }

    private fun setupNetworkCallback() {
        // Définit les critères: tout réseau ayant la capacité d'accéder à INTERNET
        val networkRequest = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()

        // Crée l'objet de rappel
        networkCallback = object : ConnectivityManager.NetworkCallback() {

            // Appelé quand une connexion internet est établie (Wi-Fi activé, données activées, etc.)
            override fun onAvailable(network: Network) {
                // Mettre à jour l'UI sur le thread principal
                runOnUiThread {
                    statusTextView.text = "Vous êtes connecté"
                }
            }

            // Appelé quand la connexion internet est perdue (Wi-Fi désactivé, plus de signal, etc.)
            override fun onLost(network: Network) {
                // Mettre à jour l'UI sur le thread principal
                runOnUiThread {
                    statusTextView.text = "Vous êtes déconnecté"
                }
            }
        }

        // Enregistre le callback pour commencer la surveillance en temps réel
        connectivityManager.registerNetworkCallback(networkRequest, networkCallback)

        // Vérifie l'état initial pour afficher le bon statut immédiatement au lancement
        checkInitialState()
    }

    private fun checkInitialState() {
        if (connectivityManager.activeNetwork != null) {
            val capabilities = connectivityManager.getNetworkCapabilities(connectivityManager.activeNetwork)
            if (capabilities != null && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) {
                // Si on est déjà connecté, on affiche immédiatement
                statusTextView.text = "Vous êtes connecté"
                return
            }
        }
        // Si aucune connexion active n'est trouvée au démarrage
        statusTextView.text = "Vous êtes déconnecté"
    }

    override fun onResume() {
        super.onResume()
        // C'est une bonne pratique de s'assurer de l'état si l'app revient au premier plan
        checkInitialState()
    }

    override fun onDestroy() {
        super.onDestroy()
        // ESSENTIEL : Désenregistrer le callback pour éviter les fuites de mémoire
        connectivityManager.unregisterNetworkCallback(networkCallback)
    }
}