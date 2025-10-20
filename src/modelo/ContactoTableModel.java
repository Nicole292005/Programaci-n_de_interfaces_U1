package modelo;

import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;
public class ContactoTableModel extends AbstractTableModel {

private final String[] columnas = {"Nombre", "Teléfono", "Email", "Categoría", "Favorito"};
private List<persona> contactos;

public ContactoTableModel() {
    this.contactos = new ArrayList<>();
}

@Override
public int getRowCount() {
    return contactos.size();
}

@Override
public int getColumnCount() {
    return columnas.length;
}

@Override
public String getColumnName(int columnIndex) {
    return columnas[columnIndex];
}

@Override
public Object getValueAt(int rowIndex, int columnIndex) {
    persona contacto = contactos.get(rowIndex);
    switch (columnIndex) {
        case 0:
            return contacto.getNombre();
        case 1:
            return contacto.getTelefono();
        case 2:
            return contacto.getEmail();
        case 3:
            return contacto.getCategoria();
        case 4:
            // IMPORTANTE: Devuelve el booleano directamente
            return contacto.isFavorito(); // En lugar de "Sí" o "No"
        default:
            return null;
    }
}

// --- ¡EL MÉTODO CLAVE! ---
@Override
public Class<?> getColumnClass(int columnIndex) {
    if (columnIndex == 4) { // Columna "Favorito"
        return Boolean.class;
    }
    return String.class; // El resto son Strings
}

public void setContactos(List<persona> contactos) {
    this.contactos = contactos;
    fireTableDataChanged(); 
}

public persona getPersonaAt(int rowIndex) {
    return contactos.get(rowIndex);
}
}