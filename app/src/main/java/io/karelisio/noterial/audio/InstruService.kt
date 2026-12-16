package io.karelisio.noterial.audio

import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService

/**
 * Lecture de l'instru en fichier écran verrouillé : notification média, boutons du casque.
 * La session appartient à l'éditeur ouvert ([AudioViewModel]), qui démarre et arrête ce service.
 */
class InstruService : MediaSessionService() {
    override fun onCreate() {
        super.onCreate()
        session?.let(::addSession)
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo) = session

    companion object {
        var session: MediaSession? = null
    }
}
