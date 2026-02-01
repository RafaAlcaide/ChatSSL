package es.studium.chatSsl;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

public class Cliente extends JFrame implements ActionListener {
	private static final long serialVersionUID = 1L;
	private SSLSocket socket;
	private DataInputStream fentrada;  // Servidor
	private DataOutputStream fsalida;  // Para hablar al servidor
	private String nombre;
	private boolean repetir = true;


	private static JTextField mensaje = new JTextField();
	private static JTextArea textarea;
	private JScrollPane scrollpane;
	private JButton boton = new JButton("Enviar");
	private JButton desconectar = new JButton("Salir");


	public Cliente(SSLSocket socket, String nombre) {
		super("Conexión del cliente chat: " + nombre);
		this.socket = socket;
		this.nombre = nombre;

		inicializarInterfaz();
		inicializarFlujos();
	}

	private void inicializarInterfaz() {
		setLayout(null);
		mensaje.setBounds(10, 10, 400, 30);
		add(mensaje);

		textarea = new JTextArea();
		textarea.setEditable(false);
		scrollpane = new JScrollPane(textarea);
		scrollpane.setBounds(10, 50, 400, 300);
		add(scrollpane);

		boton.setBounds(420, 10, 100, 30);
		add(boton);

		desconectar.setBounds(420, 50, 100, 30);
		add(desconectar);

		boton.addActionListener(this);
		desconectar.addActionListener(this);
		this.getRootPane().setDefaultButton(boton); // Enter para enviar

		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
	}


	private void inicializarFlujos() {
		try {
			fentrada = new DataInputStream(socket.getInputStream());
			fsalida = new DataOutputStream(socket.getOutputStream());
			// Mensaje de protocolo inicial
			fsalida.writeUTF("SERVIDOR> Entra en el chat... " + nombre);
		} catch (IOException ex) {
			manejarError("Error de E/S", ex);
		}
	}


	public static void main(String[] args) {
		int puerto = 6000;
		String nombre = null;

		// --- INICIO DE LA VALIDACIÓN ---
		while (true) {
			// 1. Pedimos el nombre
			nombre = JOptionPane.showInputDialog("Introduce tu nombre:");

			// 2. Comprobamos si el usuario dio a "Cancelar" o cerró la ventana
			if (nombre == null) {
				System.exit(0); // Cerramos la aplicación completamente
			}

			// 3. Comprobamos si el nombre está vacío o son solo espacios
			if (nombre.trim().isEmpty()) {
				JOptionPane.showMessageDialog(null, 
						"El nombre es obligatorio para entrar al chat.", 
						"Error de Validación", 
						JOptionPane.ERROR_MESSAGE);
				// El bucle se repite y vuelve a pedir el nombre
			} else {
				// 4. Si llegamos aquí, el nombre es válido. Rompemos el bucle.
				break;
			}
		}
		// --- FIN DE LA VALIDACIÓN ---

		System.setProperty("javax.net.ssl.trustStore", "ClientTrustStore.jks");
		System.setProperty("javax.net.ssl.trustStorePassword", "grupostudium25");

		try {
			SSLSocketFactory socketFactory = (SSLSocketFactory) SSLSocketFactory.getDefault();
			SSLSocket socket = (SSLSocket) socketFactory.createSocket("127.0.0.1", puerto);
			Cliente cliente = new Cliente(socket, nombre);
			cliente.setBounds(0, 0, 540, 400);
			cliente.setVisible(true);
			cliente.ejecutar();
		} catch (IOException ex) {
			JOptionPane.showMessageDialog(null, "Imposible conectar con el servidor \n" + ex.getMessage(),
					"<<Mensaje de Error:1>>", JOptionPane.ERROR_MESSAGE);
		}
	}

	// BUCLE DE RECEPCIÓN (Escucha al servidor)
	public void ejecutar() {
		while (repetir) {
			try {
				// Se bloquea aquí hasta recibir algo del servidor
				String texto = fentrada.readUTF(); 
				textarea.setText(texto); // Actualiza el chat
			} catch (IOException ex) {
				manejarError("Se perdió la conexión con el servidor.", ex); // Si se cierra el servidor con los clientes activos salta este mensaje
				repetir = false;
			}
		}
		cerrarConexion();
	}

	// ENVÍO DE DATOS (Eventos)
	@Override
	public void actionPerformed(ActionEvent e) {
		if (e.getSource() == boton) {
			enviarMensaje();
		} else if (e.getSource() == desconectar) {
			solicitarDesconexion();
		}
	}

	private void enviarMensaje() {
		String texto = nombre + "> " + mensaje.getText();
		try {
			mensaje.setText(""); // Limpiar campo
			fsalida.writeUTF(texto);
		} catch (IOException ex) {
			manejarError("Error enviando", ex);
		}
	}

	private void solicitarDesconexion() {
		try {
			fsalida.writeUTF("SERVIDOR> Abandona el chat... " + nombre);
			fsalida.writeUTF("*"); // Señal de fin
			repetir = false;
		} catch (IOException ex) {
			manejarError("Error al salir", ex);
		}
	}

	private void cerrarConexion() {
		try {
			socket.close();
			System.exit(0);
		} catch (IOException ex) {
			ex.printStackTrace();
		}
	}

	private void manejarError(String msg, Exception ex) {
		System.out.println(msg);
		JOptionPane.showMessageDialog(null, msg);
	}
}