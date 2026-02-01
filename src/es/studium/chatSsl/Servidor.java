package es.studium.chatSsl;

import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import javax.net.ssl.SSLSocket;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

public class Servidor extends JFrame implements ActionListener {
	private static final long serialVersionUID = 1L;
	private static final int PUERTO = 6000;
	private static SSLServerSocket servidor;

	// Control de conexiones (Array estático simple)
	static final int MAXIMO = 2; 
	static int CONEXIONES = 0;   
	static int ACTUALES = 0;     
	static SSLSocket[] tabla = new SSLSocket[MAXIMO]; // Almacén de sockets

	static JTextField mensaje = new JTextField("");
	static JTextField mensaje2 = new JTextField("");
	private JScrollPane scrollpane1;
	static JTextArea textarea;
	JButton salir = new JButton("Salir");

	public Servidor() {
		super(" VENTANA DEL SERVIDOR DE CHAT ");
		setLayout(null);

		mensaje.setBounds(10, 10, 400, 30);
		mensaje.setEditable(false);
		add(mensaje);

		mensaje2.setBounds(10, 348, 400, 30);
		mensaje2.setEditable(false);
		add(mensaje2);

		textarea = new JTextArea();
		textarea.setEditable(false);
		scrollpane1 = new JScrollPane(textarea);
		scrollpane1.setBounds(10, 50, 400, 300);
		add(scrollpane1);

		salir.setBounds(420, 10, 100, 30);
		salir.addActionListener(this);
		add(salir);

		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
	}

	public static void main(String[] args) throws Exception {
		System.setProperty("javax.net.ssl.keyStore", "serverKeyStore.jks");
		System.setProperty("javax.net.ssl.keyStorePassword", "grupostudium25");

		// Iniciar el Socket del Servidor
		SSLServerSocketFactory socketFactory = (SSLServerSocketFactory) SSLServerSocketFactory.getDefault();
		servidor = (SSLServerSocket) socketFactory.createServerSocket(PUERTO);
		System.out.println("Servidor SSL iniciado...");

		Servidor pantalla = new Servidor();
		pantalla.setBounds(0, 0, 540, 450);
		pantalla.setVisible(true);
		mensaje.setText("Número de conexiones actuales: " + 0);

		// Bucle infinito (o hasta MAXIMO) para aceptar clientes
		while (CONEXIONES < MAXIMO) {
			SSLSocket socket;
			try {
				// El programa se "congela" aquí esperando a que alguien entre
				socket = (SSLSocket) servidor.accept(); 
			} catch (IOException sex) {
				break;
			}

			tabla[CONEXIONES] = socket;
			CONEXIONES++;
			ACTUALES++;

			Hilo hilo = new Hilo(socket);
			hilo.start();
		}

		if (!servidor.isClosed()) {
			try {
				mensaje2.setForeground(Color.red);
				mensaje2.setText("Máximo Nº de conexiones establecidas: " + CONEXIONES);
				servidor.close();
			} catch (IOException ex) {
				ex.printStackTrace();
			}
		} else {
			System.out.println("Servidor finalizado...");
		}
	}

	public void actionPerformed(ActionEvent e) {
		if (e.getSource() == salir) {
			try {
				if (servidor != null && !servidor.isClosed()) {
					servidor.close();
				}
			} catch (IOException ex) {
				ex.printStackTrace();
			}
			System.exit(0);
		}
	}
}