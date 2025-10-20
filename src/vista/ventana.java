package vista;
import controlador.logica_ventana;
import java.awt.BorderLayout;
import java.awt.EventQueue;
import java.awt.Font;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.UIManager; 
import javax.swing.border.EmptyBorder;
import javax.swing.table.TableRowSorter;
import modelo.ContactoTableModel;
public class ventana extends JFrame {
public JPanel contentPane;
public JTextField txt_nombres;
public JTextField txt_telefono;
public JTextField txt_email;
public JTextField txt_buscar;
public JCheckBox chb_favorito;
public JComboBox<String> cmb_categoria;
public JButton btn_add;
public JButton btn_modificar;
public JButton btn_eliminar;
public JButton btn_exportar;
public JProgressBar progressBar;

public JTable tablaContactos;
private ContactoTableModel modeloTabla;
private TableRowSorter<ContactoTableModel> sorter;

public JScrollPane scrLista;

private JTabbedPane tabbedPane;
private JPanel panelContactos;
private JPanel panelEstadisticas;

/**
 * Launch the application.
 */
public static void main(String[] args) {
	
	// Intenta establecer el Look and Feel nativo del sistema operativo.
	// Esto hará que la aplicación se vea moderna y consistente con el SO del usuario.
	try {
		UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
	} catch (Exception e) {
		e.printStackTrace();
	}

	EventQueue.invokeLater(new Runnable() {
		public void run() {
			try {
				ventana frame = new ventana();
				frame.setVisible(true);
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
	});
}

/**
 * Create the frame.
 */
public ventana() {
	setTitle("GESTION DE CONTACTOS");
	setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
	setResizable(false);
	setBounds(100, 100, 1026, 748);
	
	contentPane = new JPanel();
	contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
	contentPane.setLayout(new BorderLayout(0, 0));
	setContentPane(contentPane);

	tabbedPane = new JTabbedPane(JTabbedPane.TOP);
	contentPane.add(tabbedPane, BorderLayout.CENTER);

	panelContactos = new JPanel();
	panelContactos.setLayout(null);
	tabbedPane.addTab("Contactos", null, panelContactos, "Gestión de contactos");

	panelEstadisticas = new JPanel();
	panelEstadisticas.setLayout(null);
	tabbedPane.addTab("Estadísticas", null, panelEstadisticas, "Estadísticas de contactos");
	
	// --- Componentes añadidos al panel de Contactos ---

	JLabel lbl_etiqueta1 = new JLabel("NOMBRES:");
	lbl_etiqueta1.setBounds(25, 41, 89, 13);
	lbl_etiqueta1.setFont(new Font("Tahoma", Font.BOLD, 15));
	panelContactos.add(lbl_etiqueta1);
	
	JLabel lbl_etiqueta2 = new JLabel("TELEFONO:");
	lbl_etiqueta2.setBounds(25, 80, 89, 13);
	lbl_etiqueta2.setFont(new Font("Tahoma", Font.BOLD, 15));
	panelContactos.add(lbl_etiqueta2);
	
	JLabel lbl_etiqueta3 = new JLabel("EMAIL:");
	lbl_etiqueta3.setBounds(25, 122, 89, 13);
	lbl_etiqueta3.setFont(new Font("Tahoma", Font.BOLD, 15));
	panelContactos.add(lbl_etiqueta3);
	
	txt_nombres = new JTextField();
	txt_nombres.setBounds(124, 28, 316, 31);
	txt_nombres.setFont(new Font("Tahoma", Font.PLAIN, 15));
	panelContactos.add(txt_nombres);
	txt_nombres.setColumns(10);
	
	txt_telefono = new JTextField();
	txt_telefono.setBounds(124, 69, 316, 31);
	txt_telefono.setFont(new Font("Tahoma", Font.PLAIN, 15));
	txt_telefono.setColumns(10);
	panelContactos.add(txt_telefono);
	
	txt_email = new JTextField();
	txt_email.setBounds(124, 110, 316, 31);
	txt_email.setFont(new Font("Tahoma", Font.PLAIN, 15));
	txt_email.setColumns(10);
	panelContactos.add(txt_email);
	
	chb_favorito = new JCheckBox("CONTACTO FAVORITO");
	chb_favorito.setBounds(24, 170, 193, 21);
	chb_favorito.setFont(new Font("Tahoma", Font.PLAIN, 15));
	panelContactos.add(chb_favorito);
	
	cmb_categoria = new JComboBox<>();
	cmb_categoria.setBounds(227, 167, 213, 31);
	panelContactos.add(cmb_categoria);
	
	String[] categorias = {"Elija una Categoria", "Familia", "Amigos", "Trabajo"};
	for (String categoria : categorias) {
	    cmb_categoria.addItem(categoria);
	}
	
	btn_add = new JButton("AGREGAR");
	btn_add.setFont(new Font("Tahoma", Font.PLAIN, 15));
	btn_add.setBounds(450, 70, 125, 65);
	panelContactos.add(btn_add);
	
	btn_modificar = new JButton("MODIFICAR");
	btn_modificar.setFont(new Font("Tahoma", Font.PLAIN, 15));
	btn_modificar.setBounds(585, 70, 125, 65);
	panelContactos.add(btn_modificar);
	
	btn_eliminar = new JButton("ELIMINAR");
	btn_eliminar.setFont(new Font("Tahoma", Font.PLAIN, 15));
	btn_eliminar.setBounds(720, 70, 125, 65);
	panelContactos.add(btn_eliminar);
	
	btn_exportar = new JButton("EXPORTAR");
	btn_exportar.setFont(new Font("Tahoma", Font.PLAIN, 15));
	btn_exportar.setBounds(855, 70, 125, 65);
	panelContactos.add(btn_exportar);
	
	modeloTabla = new ContactoTableModel();
	tablaContactos = new JTable(modeloTabla);
	
	sorter = new TableRowSorter<>(modeloTabla);
	tablaContactos.setRowSorter(sorter);
	
	tablaContactos.setFont(new Font("Tahoma", Font.PLAIN, 15));
	tablaContactos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
	
	scrLista = new JScrollPane(tablaContactos);
	scrLista.setBounds(25, 242, 971, 350);
	panelContactos.add(scrLista);
	
	progressBar = new JProgressBar();
	progressBar.setBounds(25, 600, 971, 25);
	progressBar.setIndeterminate(true);
	progressBar.setVisible(false);
	panelContactos.add(progressBar);
	
	JLabel lbl_etiqueta4 = new JLabel("BUSCAR POR NOMBRE:");
	lbl_etiqueta4.setFont(new Font("Tahoma", Font.BOLD, 15));
	lbl_etiqueta4.setBounds(25, 635, 192, 13);
	panelContactos.add(lbl_etiqueta4);
	
	txt_buscar = new JTextField();
	txt_buscar.setFont(new Font("Tahoma", Font.PLAIN, 15));
	txt_buscar.setColumns(10);
	txt_buscar.setBounds(212, 625, 784, 31);
	panelContactos.add(txt_buscar);
	
	logica_ventana lv = new logica_ventana(this);
}

public ContactoTableModel getModeloTabla() {
	return modeloTabla;
}

public TableRowSorter<ContactoTableModel> getSorter() {
	return sorter;
}

public JProgressBar getProgressBar() {
	return progressBar;
}
}