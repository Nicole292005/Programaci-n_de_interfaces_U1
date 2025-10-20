package controlador;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.io.IOException;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.RowFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.TableRowSorter;
import javax.swing.JFileChooser;
import javax.swing.SwingWorker;
import modelo.ContactoTableModel;
import modelo.persona;
import modelo.personaDAO;
import vista.ventana;
public class logica_ventana implements ActionListener, ListSelectionListener, ItemListener {
private ventana delegado;
private String nombres, email, telefono, categoria = "";
private persona persona;
private List<persona> contactos;
private boolean favorito = false;
private ContactoTableModel modeloTabla; // Referencia al modelo de la tabla
private TableRowSorter<ContactoTableModel> sorter;
public logica_ventana(ventana delegado) {
	this.delegado = delegado;
	this.modeloTabla = delegado.getModeloTabla(); // Obtenemos el modelo de la tabla desde la vista
	this.sorter = delegado.getSorter();

	iniciarCargaDeContactos();

	// --- REGISTRO DE EVENTOS (LISTENERS) ---
	this.delegado.btn_add.addActionListener(this);
	this.delegado.btn_eliminar.addActionListener(this);
	this.delegado.btn_modificar.addActionListener(this);
	
	// El ListSelectionListener ahora escucha al modelo de selección de la TABLA
	this.delegado.tablaContactos.getSelectionModel().addListSelectionListener(this);
	
	this.delegado.cmb_categoria.addItemListener(this);
	this.delegado.chb_favorito.addItemListener(this);
	this.delegado.btn_exportar.addActionListener(this);
	this.delegado.txt_buscar.getDocument().addDocumentListener(new DocumentListener(){
        @Override
        public void insertUpdate(DocumentEvent e) {
            filtrarTabla();
        }

        @Override
        public void removeUpdate(DocumentEvent e) {
            filtrarTabla();
        }

        @Override
        public void changedUpdate(DocumentEvent e) {
            filtrarTabla();
        }
    });
	
}

private void incializacionCampos() {
	nombres = delegado.txt_nombres.getText();
	email = delegado.txt_email.getText();
	telefono = delegado.txt_telefono.getText();
}

private void cargarContactosRegistrados() {
	try {
		// Leemos los contactos del archivo como siempre
		contactos = new personaDAO(new persona()).leerArchivo();
		// Quitamos el encabezado si existe
        if (!contactos.isEmpty() && contactos.get(0).getNombre().equalsIgnoreCase("NOMBRE")) {
            contactos.remove(0);
        }
		// En lugar de crear un DefaultListModel, ahora actualizamos nuestro TableModel
		modeloTabla.setContactos(contactos);
		
	} catch (IOException e) {
		JOptionPane.showMessageDialog(delegado, "Existen problemas al cargar todos los contactos");
	}
}

private void iniciarCargaDeContactos() {
    // 1. Mostrar la barra de progreso y deshabilitar controles
    delegado.getProgressBar().setVisible(true);
    delegado.btn_add.setEnabled(false);
    delegado.btn_modificar.setEnabled(false);
    delegado.btn_eliminar.setEnabled(false);
    delegado.btn_exportar.setEnabled(false);
    delegado.tablaContactos.setEnabled(false);

    // 2. Crear y ejecutar el trabajador en segundo plano
    CargadorContactos worker = new CargadorContactos();
    worker.execute();
}

private void limpiarCampos() {
	delegado.txt_nombres.setText("");
	delegado.txt_telefono.setText("");
	delegado.txt_email.setText("");
	categoria = "";
	favorito = false;
	delegado.chb_favorito.setSelected(favorito);
	delegado.cmb_categoria.setSelectedIndex(0);
	incializacionCampos();
	iniciarCargaDeContactos();
	// Limpia la selección de la tabla
	delegado.tablaContactos.clearSelection();
}

@Override
public void actionPerformed(ActionEvent e) {
	incializacionCampos(); 

	if (e.getSource() == delegado.btn_add) {
		if ((!nombres.equals("")) && (!telefono.equals("")) && (!email.equals(""))) {
			if ((!categoria.equals("Elija una Categoria")) && (!categoria.equals(""))) {
				persona = new persona(nombres, telefono, email, categoria, favorito);
				new personaDAO(persona).escribirArchivo();
				limpiarCampos();
				JOptionPane.showMessageDialog(delegado, "Contacto Registrado!!!");
			} else {
				JOptionPane.showMessageDialog(delegado, "Elija una Categoria!!!");
			}
		} else {
			JOptionPane.showMessageDialog(delegado, "Todos los campos deben ser llenados!!!");
		}
	} else if (e.getSource() == delegado.btn_eliminar) {
		// Próximamente...
	} else if (e.getSource() == delegado.btn_modificar) {
		// Próximamente...
	} else if (e.getSource() == delegado.btn_exportar) { // <-- NUEVO: Maneja el evento del botón de exportar
        exportarACSV();
    }
}

@Override
public void valueChanged(ListSelectionEvent e) {
	// e.getValueIsAdjusting() evita que el evento se dispare dos veces
	if (!e.getValueIsAdjusting()) {
		// Obtenemos el índice de la fila seleccionada en la TABLA
		int selectedRow = delegado.tablaContactos.getSelectedRow();
		
		// Verificamos que se haya seleccionado una fila válida
		if (selectedRow != -1) {
			int modelRow = delegado.tablaContactos.convertRowIndexToModel(selectedRow);
			cargarContacto(modelRow);
		}
	}
}

private void cargarContacto(int rowIndex) {
    // Obtenemos la persona directamente desde nuestro modelo de tabla
    persona p = modeloTabla.getPersonaAt(rowIndex);
    
	delegado.txt_nombres.setText(p.getNombre());
	delegado.txt_telefono.setText(p.getTelefono());
	delegado.txt_email.setText(p.getEmail());
	delegado.chb_favorito.setSelected(p.isFavorito());
	delegado.cmb_categoria.setSelectedItem(p.getCategoria());
}

private void filtrarTabla() {
    String texto = delegado.txt_buscar.getText();
    if (texto.trim().length() == 0) {
        // Si el campo está vacío, no se aplica ningún filtro
        sorter.setRowFilter(null);
    } else {
        // Se crea un filtro que no distingue entre mayúsculas y minúsculas
        // y busca el texto en cualquier columna.
        RowFilter<ContactoTableModel, Object> rf = RowFilter.regexFilter("(?i)" + texto);
        sorter.setRowFilter(rf);
    }
}

private void exportarACSV() {
    // 1. Crear un selector de archivos
    JFileChooser fileChooser = new JFileChooser();
    fileChooser.setDialogTitle("Guardar como archivo CSV");
    
    // 2. Mostrar el diálogo "Guardar"
    int userSelection = fileChooser.showSaveDialog(delegado);

    if (userSelection == JFileChooser.APPROVE_OPTION) {
        File archivoParaGuardar = fileChooser.getSelectedFile();
        
        // 3. Asegurarse de que el archivo tenga la extensión .csv
        if (!archivoParaGuardar.getAbsolutePath().endsWith(".csv")) {
            archivoParaGuardar = new File(archivoParaGuardar.getAbsolutePath() + ".csv");
        }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(archivoParaGuardar))) {
            // 4. Escribir la cabecera del CSV
            for (int i = 0; i < delegado.tablaContactos.getColumnCount(); i++) {
                bw.write(delegado.tablaContactos.getColumnName(i) + ";");
            }
            bw.newLine();

            // 5. Escribir los datos de las filas VISIBLES en la tabla
            for (int i = 0; i < delegado.tablaContactos.getRowCount(); i++) {
                for (int j = 0; j < delegado.tablaContactos.getColumnCount(); j++) {
                    Object valor = delegado.tablaContactos.getValueAt(i, j);
                    bw.write((valor == null ? "" : valor.toString()) + ";");
                }
                bw.newLine();
            }

            JOptionPane.showMessageDialog(delegado, "Contactos exportados exitosamente!", "Éxito", JOptionPane.INFORMATION_MESSAGE);

        } catch (IOException e) {
            JOptionPane.showMessageDialog(delegado, "Error al guardar el archivo: " + e.getMessage(), "Error de Exportación", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
}

@Override
public void itemStateChanged(ItemEvent e) {
	if (e.getSource() == delegado.cmb_categoria) {
		if (delegado.cmb_categoria.getSelectedItem() != null) {
			categoria = delegado.cmb_categoria.getSelectedItem().toString();
		}
	} else if (e.getSource() == delegado.chb_favorito) {
		favorito = delegado.chb_favorito.isSelected();
	}
}

private class CargadorContactos extends SwingWorker<List<persona>, Void> {

    /**
     * Este método se ejecuta en un hilo de fondo.
     * Aquí va toda la lógica que tarda tiempo (leer archivo, conectar a DB, etc.).
     */
    @Override
    protected List<persona> doInBackground() throws Exception {
        // Leemos los contactos del archivo
        List<persona> contactosLeidos = new personaDAO(new persona()).leerArchivo();
        
        // --- SIMULACIÓN DE PROCESO LARGO ---
        // Se añade una pausa de 2 segundos (2000 milisegundos) para que la barra
        // de progreso sea visible. En una aplicación real, esta línea no existiría.
        Thread.sleep(2000); 

        return contactosLeidos;
    }

    /**
     * Este método se ejecuta en el hilo de la interfaz (EDT) cuando doInBackground() termina.
     * Es seguro para actualizar componentes de Swing.
     */
    @Override
    protected void done() {
        try {
            // 1. Obtenemos el resultado de la tarea en segundo plano
            List<persona> resultado = get();
            
            // 2. Actualizamos la lista global de contactos
            contactos = resultado;
            
            // 3. Limpiamos la cabecera si existe
            if (!contactos.isEmpty() && contactos.get(0).getNombre().equalsIgnoreCase("NOMBRE")) {
                contactos.remove(0);
            }
            
            // 4. Actualizamos el modelo de la tabla con los datos
            modeloTabla.setContactos(contactos);

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(delegado, "Error al cargar los contactos.", "Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            // 5. Ocultar la barra de progreso y rehabilitar controles
            delegado.getProgressBar().setVisible(false);
            delegado.btn_add.setEnabled(true);
            delegado.btn_modificar.setEnabled(true);
            delegado.btn_eliminar.setEnabled(true);
            delegado.btn_exportar.setEnabled(true);
            delegado.tablaContactos.setEnabled(true);
        }
    }
}

private void cargarContactosRegistrados() {
    // Esta función ahora es manejada por el SwingWorker
}
}