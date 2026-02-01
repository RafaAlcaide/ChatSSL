package es.studium.chatSsl;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

import javax.net.ssl.SSLSocket;

public class Hilo extends Thread {
	private DataInputStream entrada;
	private boolean fin = false;

	public Hilo(SSLSocket socket) {
		try {
			entrada = new DataInputStream(socket.getInputStream());
		} catch (IOException e) {
			System.out.println("Error de E/S");
			e.printStackTrace();
		}
	}

	public void run() {
		Servidor.mensaje.setText("Número de conexiones actuales: " + Servidor.ACTUALES);
		while(!fin) {
			try {
				String cadena = entrada.readUTF();
				if (cadena.trim().equals("*")) {
					Servidor.ACTUALES--;
					Servidor.mensaje.setText("Número de conexioness actuales: " + Servidor.ACTUALES);
					fin = true; // rompe el bucle
				} else {
					Servidor.textarea.append(cadena + "\n");
					String textoCompleto = Servidor.textarea.getText();
					enviarMensajes(textoCompleto);
				}
			} catch (IOException ex) {
				ex.printStackTrace();
				fin = true;
			}
		}
	}
	private void enviarMensajes(String textoCompleto) {
		for(int i = 0; i < Servidor.CONEXIONES; i++) {
			SSLSocket socketCliente = Servidor.tabla[i];
			try {
				DataOutputStream salida = new DataOutputStream(socketCliente.getOutputStream());
				salida.writeUTF(textoCompleto);
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}
}