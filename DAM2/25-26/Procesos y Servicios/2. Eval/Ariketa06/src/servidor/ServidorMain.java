package servidor;

import javax.swing.SwingUtilities;

import servidor.controlador.ServerController;

public class ServidorMain {
	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> {
			new ServerController();
		});
	}
}
