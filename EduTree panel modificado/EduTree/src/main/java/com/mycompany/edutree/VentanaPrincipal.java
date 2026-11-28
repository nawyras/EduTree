package com.mycompany.edutree;

import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.util.ArrayList;
import java.util.Deque;
import java.util.ArrayDeque;
import javax.swing.*;
import javax.swing.plaf.basic.BasicButtonUI;

public class VentanaPrincipal extends JFrame {

    private static final Color AZUL_PRINCIPAL = new Color(0, 59, 92);
    private static final Color AZUL_CYAN = new Color(0, 181, 226);
    private static final Color AZUL_CLARO = new Color(232, 245, 251);
    private static final Color FONDO = new Color(245, 249, 252);
    private static final Color TEXTO = new Color(31, 54, 72);
    private static final Color BORDE = new Color(190, 218, 232);

    private Arbol arbol;
    private Papelera papelera;
    private Deque<Nodo> pilaDeshacer;
    private Deque<Nodo> pilaRehacer;
    private ArrayList<Nodo> elementosPapeleraVisibles;
    private boolean mostrandoPapelera;
    private ArchivoDatos archivoDatos;
    private ArrayList<Nodo> elementosVisibles;
    private DefaultListModel<String> modeloLista;
    private JList<String> lista;
    private JTextArea visualizador;
    private JTextField campoBusqueda;
    private JLabel estado;

    public VentanaPrincipal() {
        arbol = new Arbol();
        papelera = new Papelera();
        pilaDeshacer = new ArrayDeque<>();
        pilaRehacer = new ArrayDeque<>();
        elementosPapeleraVisibles = new ArrayList<>();
        mostrandoPapelera = false;
        archivoDatos = new ArchivoDatos();
        elementosVisibles = new ArrayList<>();
        modeloLista = new DefaultListModel<>();

        setTitle("EduTree - Organizador académico");
        setSize(1050, 680);
        setMinimumSize(new Dimension(850, 560));
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);

        construirInterfaz();
        configurarAtajosTeclado();
        actualizarLista();

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                guardarAutomaticamente();
                dispose();
                System.exit(0);
            }
        });
    }

    private void construirInterfaz() {
        setLayout(new BorderLayout(12, 12));
        getContentPane().setBackground(FONDO);

        JPanel encabezado = new JPanel(new BorderLayout(12, 10));
        encabezado.setBackground(Color.WHITE);
        encabezado.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 3, 0, AZUL_CYAN),
                BorderFactory.createEmptyBorder(12, 22, 14, 22)));

        JPanel identidad = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        identidad.setOpaque(false);

        JPanel textosTitulo = new JPanel();
        textosTitulo.setOpaque(false);
        textosTitulo.setLayout(new BoxLayout(textosTitulo, BoxLayout.Y_AXIS));

        JLabel titulo = new JLabel("EduTree");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 32));
        titulo.setForeground(AZUL_PRINCIPAL);

        JLabel subtitulo = new JLabel("Organizador académico");
        subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 15));
        subtitulo.setForeground(TEXTO);

        textosTitulo.add(titulo);
        textosTitulo.add(Box.createVerticalStrut(3));
        textosTitulo.add(subtitulo);
        identidad.add(textosTitulo);

        encabezado.add(identidad, BorderLayout.WEST);

        JPanel busqueda = new JPanel(new BorderLayout(9, 0));
        busqueda.setOpaque(false);

        campoBusqueda = new JTextField();
        campoBusqueda.setFont(new Font("SansSerif", Font.PLAIN, 15));
        campoBusqueda.setForeground(TEXTO);
        campoBusqueda.setCaretColor(AZUL_PRINCIPAL);
        campoBusqueda.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE, 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));

        JButton buscar = boton("Buscar archivo");
        buscar.addActionListener(e -> buscarArchivo());
        campoBusqueda.addActionListener(e -> buscarArchivo());

        busqueda.add(campoBusqueda, BorderLayout.CENTER);
        busqueda.add(buscar, BorderLayout.EAST);
        encabezado.add(busqueda, BorderLayout.SOUTH);

        add(encabezado, BorderLayout.NORTH);

        JPanel contenido = new JPanel(new GridLayout(1, 3, 12, 0));
        contenido.setOpaque(false);
        contenido.setBorder(BorderFactory.createEmptyBorder(4, 18, 8, 18));

        JPanel panelMaterias = panelConTitulo("Mis materias");

        lista = new JList<>(modeloLista);
        lista.setFont(new Font("SansSerif", Font.PLAIN, 15));
        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lista.setFixedCellHeight(31);
        lista.setBackground(Color.WHITE);
        lista.setForeground(TEXTO);
        lista.setSelectionBackground(AZUL_CLARO);
        lista.setSelectionForeground(AZUL_PRINCIPAL);
        lista.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        lista.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {

                JLabel etiqueta = (JLabel) super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);

                etiqueta.setBorder(BorderFactory.createEmptyBorder(4, 7, 4, 7));
                etiqueta.setFont(new Font("SansSerif", Font.PLAIN, 14));

                if (isSelected) {
                    etiqueta.setBackground(AZUL_CLARO);
                    etiqueta.setForeground(AZUL_PRINCIPAL);
                } else {
                    etiqueta.setBackground(Color.WHITE);
                    etiqueta.setForeground(TEXTO);
                }

                return etiqueta;
            }
        });

        lista.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) mostrarSeleccion();
        });

        agregarMenuContextual();

        JScrollPane scrollLista = new JScrollPane(lista);
        scrollLista.setBorder(BorderFactory.createLineBorder(BORDE));
        scrollLista.getViewport().setBackground(Color.WHITE);

        panelMaterias.add(scrollLista, BorderLayout.CENTER);
        contenido.add(panelMaterias);

        JPanel panelVisualizador = panelConTitulo("Visualizador de información");

        visualizador = new JTextArea();
        visualizador.setEditable(false);
        visualizador.setFont(new Font("Monospaced", Font.PLAIN, 13));
        visualizador.setForeground(TEXTO);
        visualizador.setBackground(Color.WHITE);
        visualizador.setCaretColor(AZUL_PRINCIPAL);
        visualizador.setLineWrap(true);
        visualizador.setWrapStyleWord(true);
        visualizador.setBorder(BorderFactory.createEmptyBorder(9, 9, 9, 9));

        agregarMenuPapeleraVisualizador();

        visualizador.setText("Selecciona una materia, carpeta o archivo.\n\n"
                + "La búsqueda mostrará aquí los nodos visitados mediante BFS.");

        JScrollPane scrollVisualizador = new JScrollPane(visualizador);
        scrollVisualizador.setBorder(BorderFactory.createLineBorder(BORDE));
        scrollVisualizador.getViewport().setBackground(Color.WHITE);

        panelVisualizador.add(scrollVisualizador, BorderLayout.CENTER);
        contenido.add(panelVisualizador);

        JPanel panelAcciones = panelConTitulo("Acciones");

        JPanel acciones = new JPanel(new GridLayout(3, 1, 10, 14));
        acciones.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
        acciones.setOpaque(false);

        JButton carpeta = boton("Crear carpeta");
        carpeta.addActionListener(e -> crearCarpetaDialogo());

        JButton archivo = boton("Ingresar archivo");
        archivo.addActionListener(e -> crearArchivoDialogo());

        JButton papelera = boton("Papelera");
        papelera.addActionListener(e -> mostrarPapelera());

        acciones.add(carpeta);
        acciones.add(archivo);
        acciones.add(papelera);

        panelAcciones.add(acciones, BorderLayout.CENTER);

        JLabel ayuda = new JLabel("<html><div style='padding:9px;color:#003B5C'>"
                + "Clic derecho sobre un elemento para ver más opciones.</div></html>");

        ayuda.setFont(new Font("SansSerif", Font.PLAIN, 11));
        panelAcciones.add(ayuda, BorderLayout.SOUTH);

        contenido.add(panelAcciones);
        add(contenido, BorderLayout.CENTER);

        estado = new JLabel("Listo");
        estado.setFont(new Font("SansSerif", Font.PLAIN, 12));
        estado.setForeground(AZUL_PRINCIPAL);
        estado.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(2, 0, 0, 0, BORDE),
                BorderFactory.createEmptyBorder(7, 20, 10, 20)));

        add(estado, BorderLayout.SOUTH);
    }

    private void configurarAtajosTeclado() {
        JRootPane raizVentana = getRootPane();

        raizVentana.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_Z, InputEvent.CTRL_DOWN_MASK), "deshacer");

        raizVentana.getActionMap().put("deshacer", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deshacerEliminacion();
            }
        });

        raizVentana.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_Y, InputEvent.CTRL_DOWN_MASK), "rehacer");

        raizVentana.getActionMap().put("rehacer", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                rehacerEliminacion();
            }
        });
    }

    private JPanel panelConTitulo(String titulo) {
        JPanel panel = new JPanel(new BorderLayout(6, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE, 1),
                BorderFactory.createEmptyBorder(11, 11, 11, 11)));

        JLabel etiqueta = new JLabel(titulo);
        etiqueta.setFont(new Font("SansSerif", Font.BOLD, 16));
        etiqueta.setForeground(AZUL_PRINCIPAL);
        etiqueta.setBorder(BorderFactory.createEmptyBorder(0, 1, 5, 1));

        panel.add(etiqueta, BorderLayout.NORTH);
        return panel;
    }

    private JButton boton(String texto) {
        JButton b = new JButton(texto);
        b.setUI(new BasicButtonUI());
        b.setFont(new Font("SansSerif", Font.BOLD, 14));
        b.setForeground(Color.WHITE);
        b.setBackground(AZUL_PRINCIPAL);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setBorderPainted(true);
        b.setFocusPainted(false);
        b.setRolloverEnabled(false);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AZUL_PRINCIPAL, 2),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        b.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                b.setBackground(AZUL_CYAN);
                b.setForeground(Color.WHITE);
                b.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(AZUL_CYAN, 2),
                        BorderFactory.createEmptyBorder(10, 15, 10, 15)));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                b.setBackground(AZUL_PRINCIPAL);
                b.setForeground(Color.WHITE);
                b.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(AZUL_PRINCIPAL, 2),
                        BorderFactory.createEmptyBorder(10, 15, 10, 15)));
            }
        });

        return b;
    }

    private Nodo seleccionado() {
        int indice = lista.getSelectedIndex();

        if (indice < 0 || indice >= elementosVisibles.size()) {
            return null;
        }

        return elementosVisibles.get(indice);
    }

    private void actualizarLista() {
        elementosVisibles.clear();
        modeloLista.clear();

        ArrayList<String> lineas = new ArrayList<>();

        arbol.obtenerElementos(arbol.getRaiz(), 0, elementosVisibles, lineas);

        for (String linea : lineas) {
            modeloLista.addElement(linea);
        }

        estado.setText("Elementos registrados: " + (elementosVisibles.size() - 1));
    }

    private void mostrarSeleccion() {
        Nodo n = seleccionado();

        if (n == null) return;

        visualizador.setText("Nombre: " + n.getNombre()
                + "\nTipo: " + n.getTipo()
                + "\nRuta: " + arbol.obtenerRuta(n)
                + "\nElementos contenidos: " + n.getHijos().size());
    }

    private void crearMateria() {
        String nombre = JOptionPane.showInputDialog(this, "Nombre de la materia:");

        if (nombre == null) return;

        try {
            arbol.crearMateria(nombre);
            actualizarLista();
            estado.setText("Materia creada.");
        } catch (IllegalArgumentException ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void crearCarpetaDialogo() {
        JTextField campoNombre = new JTextField(22);

        JCheckBox tareas = new JCheckBox("Tareas");
        JCheckBox actividades = new JCheckBox("Actividades");

        JPanel formulario = new JPanel(new GridLayout(0, 1, 5, 6));

        formulario.add(new JLabel("Nombre de la carpeta:"));
        formulario.add(campoNombre);
        formulario.add(new JLabel("¿Usar subcarpetas preestablecidas?"));
        formulario.add(tareas);
        formulario.add(actividades);

        int opcion = JOptionPane.showConfirmDialog(
                this, formulario, "Crear carpeta",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (opcion == JOptionPane.OK_OPTION) {
            try {
                Nodo carpeta = arbol.crearMateria(campoNombre.getText());

                if (tareas.isSelected()) {
                    arbol.crearCarpeta(carpeta, "Tareas");
                }

                if (actividades.isSelected()) {
                    arbol.crearCarpeta(carpeta, "Actividades");
                }

                actualizarLista();
                estado.setText("Carpeta creada correctamente.");

            } catch (IllegalArgumentException ex) {
                mostrarError(ex.getMessage());
            }
        }
    }

    private void crearArchivoDialogo() {
        ArrayList<Nodo> carpetas = new ArrayList<>();
        ArrayList<String> rutas = new ArrayList<>();

        recopilarCarpetas(arbol.getRaiz(), carpetas, rutas);

        if (carpetas.isEmpty()) {
            mostrarError("No hay carpetas disponibles.");
            return;
        }

        JTextField campoNombre = new JTextField(22);

        JComboBox<String> selectorCarpeta =
                new JComboBox<>(rutas.toArray(new String[0]));

        JPanel formulario = new JPanel(new GridLayout(4, 1, 5, 7));

        formulario.add(new JLabel("Nombre del archivo (incluye extensión):"));
        formulario.add(campoNombre);
        formulario.add(new JLabel("Guardar en carpeta:"));
        formulario.add(selectorCarpeta);

        int opcion = JOptionPane.showConfirmDialog(
                this, formulario, "Ingresar archivo",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (opcion == JOptionPane.OK_OPTION) {
            try {
                int indice = selectorCarpeta.getSelectedIndex();

                if (indice < 0) {
                    mostrarError("Selecciona una ubicación.");
                    return;
                }

                Nodo destino = carpetas.get(indice);

                arbol.crearArchivo(destino, campoNombre.getText());

                actualizarLista();

                estado.setText("Archivo registrado en " + destino.getNombre() + ".");

            } catch (IllegalArgumentException ex) {
                mostrarError(ex.getMessage());
            }
        }
    }

    private void recopilarCarpetas(
            Nodo actual,
            ArrayList<Nodo> carpetas,
            ArrayList<String> rutas) {

        if (actual.esCarpeta()) {
            carpetas.add(actual);
            rutas.add(arbol.obtenerRuta(actual));
        }

        for (Nodo hijo : actual.getHijos()) {
            recopilarCarpetas(hijo, carpetas, rutas);
        }
    }

    private void agregarMenuContextual() {
        lista.addMouseListener(new MouseAdapter() {

            private void mostrarMenu(MouseEvent e) {
                if (!e.isPopupTrigger()) return;

                int indice = lista.locationToIndex(e.getPoint());

                if (indice < 0) return;

                lista.setSelectedIndex(indice);

                Nodo elemento = elementosVisibles.get(indice);
                JPopupMenu menu = new JPopupMenu();

                JMenuItem renombrar = new JMenuItem("Renombrar");
                JMenuItem papeleraItem = new JMenuItem("Enviar a papelera");

                renombrar.addActionListener(ev -> renombrarSeleccionado());
                papeleraItem.addActionListener(ev -> enviarSeleccionadoPapelera());

                menu.add(renombrar);
                menu.add(papeleraItem);

                menu.show(lista, e.getX(), e.getY());
            }

            @Override
            public void mousePressed(MouseEvent e) {
                mostrarMenu(e);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                mostrarMenu(e);
            }
        });
    }

    private void renombrarSeleccionado() {
        Nodo n = seleccionado();

        if (n == null || n == arbol.getRaiz()) return;

        String nombre = JOptionPane.showInputDialog(this, "Nuevo nombre:", n.getNombre());

        if (nombre == null) return;

        if (arbol.renombrar(n, nombre)) {
            actualizarLista();
            estado.setText("Elemento renombrado.");
        } else {
            mostrarError("Nombre inválido o repetido.");
        }
    }

    private void eliminarSeleccionado() {
        enviarSeleccionadoPapelera();
    }

    private void enviarSeleccionadoPapelera() {
        Nodo n = seleccionado();

        if (n == null || n == arbol.getRaiz()) return;

        int opcion = JOptionPane.showConfirmDialog(
                this,
                "¿Enviar \"" + n.getNombre() + "\" a la papelera?",
                "Confirmar",
                JOptionPane.YES_NO_OPTION);

        if (opcion == JOptionPane.YES_OPTION) {
            if (arbol.enviarPapelera(n, papelera)) {
                pilaDeshacer.push(n);
                pilaRehacer.clear();
                actualizarLista();

                visualizador.setText(
                        "Elemento enviado a la papelera.\nCtrl+Z: deshacer | Ctrl+Y: rehacer");

                mostrandoPapelera = false;
                estado.setText("Elemento enviado a la papelera.");
            }
        }
    }

    private void mostrarPapelera() {
        mostrandoPapelera = true;
        elementosPapeleraVisibles.clear();

        StringBuilder texto = new StringBuilder();

        texto.append("PAPELERA\n");
        texto.append("Elementos enviados: ")
                .append(papelera.getElementos().size()).append("\n\n");

        if (papelera.estaVacia()) {
            texto.append("La papelera está vacía.");
        } else {
            for (int i = 0; i < papelera.getElementos().size(); i++) {
                Nodo elemento = papelera.getElementos().get(i);

                elementosPapeleraVisibles.add(elemento);

                texto.append(i + 1).append(". ")
                        .append(elemento.getNombre())
                        .append(" [").append(elemento.getTipo()).append("]\n");
            }

            texto.append("\nClic derecho sobre un elemento para recuperarlo "
                    + "o eliminarlo definitivamente.");
        }

        visualizador.setText(texto.toString());

        estado.setText("Papelera: " + elementosPapeleraVisibles.size() + " elemento(s).");
    }

    private void agregarMenuPapeleraVisualizador() {
        visualizador.addMouseListener(new MouseAdapter() {

            private void mostrarMenu(MouseEvent e) {
                if (!e.isPopupTrigger() || !mostrandoPapelera
                        || elementosPapeleraVisibles.isEmpty()) return;

                int posicion = visualizador.viewToModel2D(e.getPoint());
                int indice;

                try {
                    int inicio = visualizador.getLineOfOffset(posicion);
                    indice = inicio - 3;
                } catch (Exception ex) {
                    return;
                }

                if (indice < 0 || indice >= elementosPapeleraVisibles.size()) {
                    return;
                }

                Nodo elemento = elementosPapeleraVisibles.get(indice);

                JPopupMenu menu = new JPopupMenu();

                JMenuItem recuperar = new JMenuItem("Recuperar");
                JMenuItem eliminar = new JMenuItem("Eliminar definitivamente");

                recuperar.addActionListener(ev -> recuperarDePapelera(elemento));
                eliminar.addActionListener(ev -> eliminarDefinitivamente(elemento));

                menu.add(recuperar);
                menu.add(eliminar);

                menu.show(visualizador, e.getX(), e.getY());
            }

            @Override
            public void mousePressed(MouseEvent e) {
                mostrarMenu(e);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                mostrarMenu(e);
            }
        });
    }

    private void recuperarDePapelera(Nodo elemento) {
        if (papelera.recuperar(elemento)) {
            pilaDeshacer.removeFirstOccurrence(elemento);
            pilaRehacer.removeFirstOccurrence(elemento);
            mostrandoPapelera = false;
            actualizarLista();

            visualizador.setText("Elemento recuperado correctamente.");
            estado.setText("Elemento recuperado.");
        } else {
            mostrarError("No se pudo recuperar. Puede existir otro elemento con el mismo nombre.");
        }

        mostrarPapelera();
    }

    private void eliminarDefinitivamente(Nodo elemento) {
        int opcion = JOptionPane.showConfirmDialog(
                this,
                "¿Eliminar definitivamente \"" + elemento.getNombre() + "\"?",
                "Eliminar definitivamente",
                JOptionPane.YES_NO_OPTION);

        if (opcion == JOptionPane.YES_OPTION) {
            papelera.eliminarDefinitivamente(elemento);
            pilaDeshacer.removeFirstOccurrence(elemento);
            pilaRehacer.removeFirstOccurrence(elemento);
            elemento.setPadre(null);

            mostrarPapelera();
            estado.setText("Elemento eliminado definitivamente.");
        }
    }

    private void deshacerEliminacion() {
        if (pilaDeshacer.isEmpty()) {
            estado.setText("No hay eliminaciones para deshacer.");
            return;
        }

        Nodo elemento = pilaDeshacer.pop();

        if (papelera.recuperar(elemento)) {
            pilaRehacer.push(elemento);
            mostrandoPapelera = false;
            actualizarLista();

            visualizador.setText("Se recuperó: " + elemento.getNombre());
            estado.setText("Deshacer: elemento recuperado.");
        } else {
            pilaDeshacer.push(elemento);

            mostrarError("No se pudo recuperar el elemento. Verifica si su carpeta original existe y no tiene otro elemento con el mismo nombre.");
        }
    }

    private void rehacerEliminacion() {
        if (pilaRehacer.isEmpty()) {
            estado.setText("No hay acciones para rehacer.");
            return;
        }

        Nodo elemento = pilaRehacer.pop();

        if (arbol.enviarPapelera(elemento, papelera)) {
            pilaDeshacer.push(elemento);
            mostrandoPapelera = false;
            actualizarLista();

            visualizador.setText("Se volvió a enviar a la papelera: " + elemento.getNombre());
            estado.setText("Rehacer: elemento enviado a la papelera.");
        } else {
            pilaRehacer.push(elemento);
            mostrarError("No se pudo rehacer la eliminación.");
        }
    }

    private void buscarArchivo() {
        String fragmento = campoBusqueda.getText();

        if (fragmento == null || fragmento.trim().isEmpty()) {
            mostrarError("Escribe al menos algunos caracteres para buscar.");
            return;
        }

        ArrayList<Nodo> visitados = new ArrayList<>();

        ArrayList<Nodo> coincidencias =
                arbol.buscarCoincidenciasBFS(fragmento, visitados);

        StringBuilder recorrido = new StringBuilder();

        recorrido.append("BÚSQUEDA POR ANCHURA (BFS)\n\n");
        recorrido.append("Texto buscado: ").append(fragmento).append("\n\n");
        recorrido.append("Nodos visitados: ").append(visitados.size()).append("\n");

        for (int i = 0; i < visitados.size(); i++) {
            Nodo nodo = visitados.get(i);

            recorrido.append(i + 1).append(". ")
                    .append(nodo.getNombre()).append(" [")
                    .append(nodo.getTipo()).append("]\n");
        }

        if (coincidencias.isEmpty()) {
            recorrido.append("\nNo se encontraron archivos coincidentes.");

            visualizador.setText(recorrido.toString());
            estado.setText("Sin coincidencias.");
            return;
        }

        Nodo elegido = coincidencias.get(0);

        if (coincidencias.size() > 1) {
            String[] opciones = new String[coincidencias.size()];

            for (int i = 0; i < coincidencias.size(); i++) {
                Nodo archivo = coincidencias.get(i);

                opciones[i] = archivo.getNombre()
                        + "  —  " + arbol.obtenerRuta(archivo);
            }

            String seleccion = (String) JOptionPane.showInputDialog(
                    this,
                    "Se encontraron varias coincidencias. Selecciona un archivo:",
                    "Coincidencias de búsqueda",
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    opciones,
                    opciones[0]);

            if (seleccion == null) {
                visualizador.setText(recorrido.toString());
                estado.setText("Búsqueda realizada: "
                        + coincidencias.size() + " coincidencias.");
                return;
            }

            for (int i = 0; i < opciones.length; i++) {
                if (opciones[i].equals(seleccion)) {
                    elegido = coincidencias.get(i);
                    break;
                }
            }
        }

        recorrido.append("\nCOINCIDENCIAS: ").append(coincidencias.size());
        recorrido.append("\n\nARCHIVO SELECCIONADO: ")
                .append(elegido.getNombre());
        recorrido.append("\nRuta: ").append(arbol.obtenerRuta(elegido));

        visualizador.setText(recorrido.toString());

        estado.setText("Se encontraron "
                + coincidencias.size() + " coincidencia(s).");
    }

    private void guardarComo() {
        JFileChooser selector = new JFileChooser();
        selector.setSelectedFile(new File("edutree.dat"));

        if (selector.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                archivoDatos.guardar(arbol, selector.getSelectedFile());
                estado.setText("Información guardada.");
            } catch (Exception ex) {
                mostrarError("No se pudo guardar: " + ex.getMessage());
            }
        }
    }

    private void guardarAutomaticamente() {
        try {
            archivoDatos.guardar(arbol, new File("edutree.dat"));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "No se pudo guardar automáticamente: " + ex.getMessage());
        }
    }

    private void cargarDatos() {
        JFileChooser selector = new JFileChooser();

        if (selector.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                arbol = archivoDatos.cargar(selector.getSelectedFile());

                actualizarLista();

                visualizador.setText("Datos cargados correctamente.");
                estado.setText("Información cargada.");

            } catch (Exception ex) {
                mostrarError("No se pudo cargar: " + ex.getMessage());
            }
        }
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(
                this, mensaje, "Aviso", JOptionPane.WARNING_MESSAGE);
    }
}