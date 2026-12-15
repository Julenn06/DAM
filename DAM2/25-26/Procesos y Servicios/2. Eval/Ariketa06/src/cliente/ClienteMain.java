package cliente;

import javax.swing.SwingUtilities;

import cliente.controlador.ClientController;

public class ClienteMain {
	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> {
			new ClientController();
		});
	}
}
