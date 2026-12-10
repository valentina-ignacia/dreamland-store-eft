package cl.dreamland.dao;

public class PersistenciaException extends Exception { // creación de excepción personalizada

    // Error de almacenamiento. Mensaje que se muestra en el área de mensajes

    public PersistenciaException(String mensaje) {
        super(mensaje); // para transmitir el mensaje de rror
    }

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje,causa); // transmite el mensaje y conversa la excepcion original
    }

}
