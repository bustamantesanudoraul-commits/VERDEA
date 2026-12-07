package verdea;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.awt.image.BufferedImage;
import java.net.URLConnection;
import java.net.URI;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;

public class VerdeaApp extends JFrame {
    private static final Color GREEN = new Color(36, 91, 65);
    private static final Color DARK = new Color(27, 57, 43);
    private static final Color CREAM = new Color(239, 243, 234);
    private static final Color BG = new Color(249, 250, 247);
    private static final Color MUTED = new Color(105, 116, 106);

    static class Plant {
        String name, scientific, family, origin, light, water, soil, climate, description, fertilizer, purchaseUrl, imageUrl;
        int waterDays;
        Plant(String name, String scientific, String family, String origin, String light,
              String water, String soil, String climate, String description,
              String fertilizer, int waterDays, String purchaseUrl, String imageUrl) {
            this.name=name; this.scientific=scientific; this.family=family; this.origin=origin;
            this.light=light; this.water=water; this.soil=soil; this.climate=climate;
            this.description=description; this.fertilizer=fertilizer; this.waterDays=waterDays;
            this.purchaseUrl=purchaseUrl; this.imageUrl=imageUrl;
        }
    }

    private final List<Plant> plants = new ArrayList<>();
    private final Set<String> favorites = new LinkedHashSet<>();
    private final Map<String, LocalDate> wateringDates = new LinkedHashMap<>();
    private final DefaultListModel<String> favoriteModel = new DefaultListModel<>();
    private final DefaultListModel<String> calendarModel = new DefaultListModel<>();
    private final JPanel catalogPanel = new JPanel();
    private final JTextField searchField = new JTextField();
    private final JComboBox<String> categoryFilter = new JComboBox<>(new String[]{"Todas", "Interior", "Exterior", "Suculentas", "Árboles", "Aromáticas"});
    private final JTextArea detailArea = new JTextArea();
    private final JLabel detailTitle = new JLabel("Selecciona una planta");
    private final JLabel photoPreview = new JLabel("Aquí aparecerá tu fotografía", SwingConstants.CENTER);
    private final JLabel photoFileLabel = new JLabel("Ninguna fotografía seleccionada");
    private File selectedPhoto;

    public VerdeaApp() {
        setTitle("VERDÉA | Enciclopedia de plantas");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 650));
        setSize(1180, 800);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG);
        loadPlants();
        buildUI();
        showCatalog();
    }

    private void loadPlants() {
        plants.add(new Plant("Monstera deliciosa", "Monstera deliciosa", "Araceae", "América Central",
            "Luz brillante indirecta; evita el sol fuerte directo.", "Riega cuando los primeros 3–5 cm del sustrato estén secos.",
            "Sustrato aireado y con buen drenaje.", "Tropical; prefiere temperaturas templadas y humedad moderada-alta.",
            "Planta tropical trepadora reconocida por sus hojas grandes con perforaciones naturales.",
            "Fertilizante equilibrado para plantas de follaje durante primavera y verano, siguiendo la etiqueta.", 7,
            "https://www.google.com/search?tbm=shop&q=monstera+deliciosa",
            "https://images.unsplash.com/photo-1614594975525-e45190c55d0b?auto=format&fit=crop&w=700&q=85"));
        plants.add(new Plant("Poto", "Epipremnum aureum", "Araceae", "Islas del Pacífico",
            "Luz indirecta media o brillante; tolera luz baja.", "Deja secar parte del sustrato entre riegos.",
            "Mezcla para interior con drenaje.", "Cálido; proteger de frío y corrientes intensas.",
            "Enredadera resistente de hojas verdes o variegadas; puede crecer en maceta colgante.",
            "Fertilizante equilibrado diluido durante la época de crecimiento.", 8,
            "https://www.google.com/search?tbm=shop&q=poto+epipremnum+aureum",
            "https://upload.wikimedia.org/wikipedia/commons/3/3d/Epipremnum_aureum_%28Golden_Pothos%29.jpg"));
        plants.add(new Plant("Lengua de suegra", "Dracaena trifasciata", "Asparagaceae", "África occidental",
            "Luz indirecta; tolera condiciones de poca luz.", "Riego espaciado; deja secar completamente el sustrato.",
            "Sustrato para cactus o suculentas, muy drenante.", "Cálido; no tolera heladas.",
            "Planta de hojas rígidas y verticales. Es tolerante a periodos breves de sequía.",
            "Fertilizante para suculentas, ocasionalmente en temporada de crecimiento.", 18,
            "https://www.google.com/search?tbm=shop&q=dracaena+trifasciata",
            "https://upload.wikimedia.org/wikipedia/commons/5/52/Dracaena_Trifasciata_%28Snake_Plant%29.jpg"));
        plants.add(new Plant("Albahaca", "Ocimum basilicum", "Lamiaceae", "Asia tropical",
            "Al menos 5–6 horas de luz solar, adaptando gradualmente.", "Mantén el sustrato ligeramente húmedo, sin encharcar.",
            "Suelo fértil, suelto y con drenaje.", "Cálido y soleado; sensible al frío.",
            "Hierba aromática de hojas comestibles. Pellizcar puntas favorece una planta más ramificada.",
            "Composta madura o fertilizante suave para hierbas comestibles.", 2,
            "https://www.google.com/search?tbm=shop&q=semillas+de+albahaca",
            "https://images.unsplash.com/photo-1618375569909-3c8616cf7733?auto=format&fit=crop&w=700&q=85"));
        plants.add(new Plant("Sábila", "Aloe vera", "Asphodelaceae", "Península arábiga",
            "Mucha luz; puede recibir sol suave tras aclimatación.", "Riega solo cuando el sustrato esté completamente seco.",
            "Sustrato mineral para cactus, con excelente drenaje.", "Cálido y seco; proteger de heladas.",
            "Suculenta que almacena agua en sus hojas carnosas. Evita el exceso de riego.",
            "Fertilizante para cactus muy diluido y poco frecuente.", 20,
            "https://www.google.com/search?tbm=shop&q=aloe+vera+planta",
            "https://images.unsplash.com/photo-1509423350716-97f9360b4e09?auto=format&fit=crop&w=700&q=85"));
        plants.add(new Plant("Limón", "Citrus × limon", "Rutaceae", "Asia",
            "Sol directo varias horas al día.", "Riego profundo cuando la capa superior comience a secarse; ajusta según clima y maceta.",
            "Suelo ligeramente ácido, fértil y bien drenado.", "Cálido y soleado; proteger de heladas.",
            "Árbol frutal perenne. Necesita buena iluminación, espacio y nutrientes para desarrollarse.",
            "Fertilizante específico para cítricos, siguiendo dosis y frecuencia del fabricante.", 4,
            "https://www.google.com/search?tbm=shop&q=arbol+limon",
            "https://images.unsplash.com/photo-1590502593747-42a996133562?auto=format&fit=crop&w=700&q=85"));
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(BG);
        root.add(buildHeader(), BorderLayout.NORTH);
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.BOLD, 14));
        tabs.addTab("  Enciclopedia  ", buildCatalogTab());
        tabs.addTab("  Favoritos  ", buildFavoritesTab());
        tabs.addTab("  Calendario de riego  ", buildCalendarTab());
        tabs.addTab("  Guía por fotografía  ", buildPhotoTab());
        root.add(tabs, BorderLayout.CENTER);
        setContentPane(root);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(18, 8));
        header.setBackground(Color.WHITE);
        header.setBorder(new EmptyBorder(15, 24, 15, 24));
        JLabel logo = new JLabel("verdéa.");
        logo.setFont(new Font("Serif", Font.BOLD, 36));
        logo.setForeground(GREEN);
        header.add(logo, BorderLayout.WEST);
        JLabel subtitle = new JLabel("ENCICLOPEDIA Y GUÍA DE CUIDADO DE PLANTAS");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 11));
        subtitle.setForeground(MUTED);
        header.add(subtitle, BorderLayout.CENTER);
        return header;
    }

    private JPanel buildCatalogTab() {
        JPanel page = new JPanel(new BorderLayout(14, 14));
        page.setBackground(BG);
        page.setBorder(new EmptyBorder(20, 22, 20, 22));
        JPanel top = new JPanel(new BorderLayout(10, 8));
        top.setOpaque(false);
        JPanel intro = new JPanel(); intro.setOpaque(false); intro.setLayout(new BoxLayout(intro, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Explora el mundo de las plantas"); title.setFont(new Font("SansSerif", Font.BOLD, 25)); title.setForeground(DARK);
        JLabel desc = new JLabel("Consulta fichas, aprende sus cuidados y crea tu propia colección."); desc.setForeground(MUTED);
        intro.add(title); intro.add(Box.createVerticalStrut(5)); intro.add(desc);
        top.add(intro, BorderLayout.NORTH);
        JPanel filters = new JPanel(new BorderLayout(10, 0)); filters.setOpaque(false);
        searchField.setFont(new Font("SansSerif", Font.PLAIN, 15)); searchField.setPreferredSize(new Dimension(300, 38));
        searchField.setBorder(new CompoundBorder(new LineBorder(new Color(215, 224, 214)), new EmptyBorder(7, 10, 7, 10)));
        searchField.setToolTipText("Buscar por nombre común, científico o familia");
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { showCatalog(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { showCatalog(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { showCatalog(); }
        });
        categoryFilter.addActionListener(e -> showCatalog());
        filters.add(searchField, BorderLayout.CENTER); filters.add(categoryFilter, BorderLayout.EAST);
        top.add(filters, BorderLayout.SOUTH);
        page.add(top, BorderLayout.NORTH);
        catalogPanel.setBackground(BG); catalogPanel.setLayout(new GridLayout(0, 2, 14, 14));
        JScrollPane scroll = new JScrollPane(catalogPanel); scroll.setBorder(null); scroll.getVerticalScrollBar().setUnitIncrement(16);
        page.add(scroll, BorderLayout.CENTER);
        return page;
    }

    private JPanel buildFavoritesTab() {
        JPanel p = basePage();
        JLabel title = sectionTitle("Mis plantas favoritas"); p.add(title, BorderLayout.NORTH);
        JList<String> list = new JList<>(favoriteModel); list.setFont(new Font("SansSerif", Font.PLAIN, 16)); list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) { Plant plant=findPlant(list.getSelectedValue()); if (plant!=null) showDetails(plant); } });
        JButton remove = button("Quitar de favoritos"); remove.addActionListener(e -> { String s=list.getSelectedValue(); if(s!=null){ favorites.remove(s); refreshFavorites(); } });
        JPanel south = new JPanel(new FlowLayout(FlowLayout.LEFT)); south.setOpaque(false); south.add(remove);
        p.add(new JScrollPane(list), BorderLayout.CENTER); p.add(south, BorderLayout.SOUTH);
        return p;
    }

    private JPanel buildCalendarTab() {
        JPanel p = basePage();
        JLabel title = sectionTitle("Calendario de riego"); p.add(title, BorderLayout.NORTH);
        JPanel content = new JPanel(new BorderLayout(12, 12)); content.setOpaque(false);
        JLabel info = new JLabel("Programa una fecha de riego para cada planta. Las fechas se muestran en esta sesión."); info.setForeground(MUTED);
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8)); form.setOpaque(false);
        JComboBox<String> plantBox = new JComboBox<>(); for(Plant plant:plants) plantBox.addItem(plant.name);
        JTextField dateField = new JTextField(LocalDate.now().plusDays(plantBox.getSelectedIndex()>=0?7:7).toString(), 10);
        JButton add = button("Agregar recordatorio");
        add.addActionListener(e -> { try { String name=(String)plantBox.getSelectedItem(); LocalDate date=LocalDate.parse(dateField.getText().trim()); wateringDates.put(name,date); refreshCalendar(); } catch(Exception ex){ JOptionPane.showMessageDialog(this,"Escribe la fecha como AAAA-MM-DD.","Fecha no válida",JOptionPane.WARNING_MESSAGE); } });
        form.add(new JLabel("Planta:")); form.add(plantBox); form.add(new JLabel("Fecha (AAAA-MM-DD):")); form.add(dateField); form.add(add);
        JList<String> list = new JList<>(calendarModel); list.setFont(new Font("SansSerif",Font.PLAIN,15));
        JButton remove = button("Eliminar recordatorio seleccionado"); remove.addActionListener(e -> { String s=list.getSelectedValue(); if(s!=null){ String name=s.substring(0,s.indexOf(" — ")); wateringDates.remove(name); refreshCalendar(); } });
        JPanel north = new JPanel(); north.setOpaque(false); north.setLayout(new BoxLayout(north,BoxLayout.Y_AXIS)); north.add(info); north.add(Box.createVerticalStrut(10)); north.add(form);
        content.add(north,BorderLayout.NORTH); content.add(new JScrollPane(list),BorderLayout.CENTER); content.add(remove,BorderLayout.SOUTH);
        p.add(content,BorderLayout.CENTER); refreshCalendar(); return p;
    }

    private JPanel buildPhotoTab() {
        JPanel p = basePage();
        JLabel title = sectionTitle("Guía de plantas mediante fotografía"); p.add(title, BorderLayout.NORTH);
        JPanel content = new JPanel(new GridLayout(1,2,18,0)); content.setOpaque(false);
        JPanel left = new JPanel(); left.setOpaque(false); left.setLayout(new BoxLayout(left,BoxLayout.Y_AXIS));
        photoPreview.setPreferredSize(new Dimension(360,260)); photoPreview.setMaximumSize(new Dimension(420,300));
        photoPreview.setBorder(new LineBorder(new Color(215,224,214))); photoPreview.setOpaque(true); photoPreview.setBackground(Color.WHITE);
        photoPreview.setAlignmentX(Component.LEFT_ALIGNMENT);
        JButton choose = button("Seleccionar fotografía"); choose.setAlignmentX(Component.LEFT_ALIGNMENT);
        choose.addActionListener(e -> choosePhoto());
        photoFileLabel.setForeground(MUTED); photoFileLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        left.add(photoPreview); left.add(Box.createVerticalStrut(12)); left.add(choose); left.add(Box.createVerticalStrut(8)); left.add(photoFileLabel);
        JPanel right = new JPanel(); right.setOpaque(false); right.setLayout(new BoxLayout(right,BoxLayout.Y_AXIS));
        JLabel how = new JLabel("Completa la guía"); how.setFont(new Font("SansSerif",Font.BOLD,19)); how.setForeground(DARK);
        right.add(how); right.add(Box.createVerticalStrut(10));
        right.add(new JLabel("Selecciona la planta que más se parece a tu fotografía:"));
        JComboBox<String> choices = new JComboBox<>(); for(Plant plant:plants) choices.addItem(plant.name);
        right.add(Box.createVerticalStrut(8)); right.add(choices);
        JTextArea result = new JTextArea(10,28); result.setLineWrap(true); result.setWrapStyleWord(true); result.setEditable(false); result.setFont(new Font("SansSerif",Font.PLAIN,14)); result.setBackground(new Color(244,247,241)); result.setBorder(new EmptyBorder(12,12,12,12));
        JButton guide = button("Ver guía de cuidados"); guide.addActionListener(e -> { Plant plant=findPlant((String)choices.getSelectedItem()); if(plant!=null) result.setText("Posible planta seleccionada: "+plant.name+" ("+plant.scientific+")\n\nIluminación: "+plant.light+"\n\nRiego: "+plant.water+"\n\nSuelo: "+plant.soil+"\n\nNota: esta versión muestra una guía según la planta que selecciones; no identifica automáticamente la especie a partir de la foto."); });
        right.add(Box.createVerticalStrut(12)); right.add(guide); right.add(Box.createVerticalStrut(12)); right.add(new JScrollPane(result));
        JLabel note = new JLabel("Para identificación automática puedes consultar PlantNet."); note.setForeground(MUTED); note.setFont(new Font("SansSerif",Font.ITALIC,12));
        JButton plantnet = linkButton("Abrir PlantNet", "https://identify.plantnet.org/"); right.add(Box.createVerticalStrut(8)); right.add(note); right.add(plantnet);
        content.add(left); content.add(right); p.add(content,BorderLayout.CENTER); return p;
    }

    private JPanel basePage() { JPanel p=new JPanel(new BorderLayout(12,12)); p.setBackground(BG); p.setBorder(new EmptyBorder(22,24,22,24)); return p; }
    private JLabel sectionTitle(String s) { JLabel l=new JLabel(s); l.setFont(new Font("SansSerif",Font.BOLD,24)); l.setForeground(DARK); return l; }

    private void showCatalog() {
        if(catalogPanel==null) return;
        catalogPanel.removeAll();
        String q=searchField.getText().trim().toLowerCase(); String cat=(String)categoryFilter.getSelectedItem(); int count=0;
        for(Plant plant:plants){
            boolean matches=(plant.name.toLowerCase().contains(q)||plant.scientific.toLowerCase().contains(q)||plant.family.toLowerCase().contains(q));
            boolean category=cat.equals("Todas") || (cat.equals("Interior") && (plant.name.equals("Monstera deliciosa")||plant.name.equals("Poto"))) || (cat.equals("Exterior") && plant.name.equals("Limón")) || (cat.equals("Suculentas") && (plant.name.equals("Sábila")||plant.name.equals("Lengua de suegra"))) || (cat.equals("Árboles") && plant.name.equals("Limón")) || (cat.equals("Aromáticas") && plant.name.equals("Albahaca"));
            if(matches&&category){catalogPanel.add(createPlantCard(plant));count++;}
        }
        if(count==0){ JLabel empty=new JLabel("No se encontraron plantas. Prueba otra búsqueda."); empty.setForeground(MUTED); catalogPanel.add(empty); }
        catalogPanel.revalidate(); catalogPanel.repaint();
    }

    private JPanel createPlantCard(Plant plant) {
        JPanel card=new JPanel(new BorderLayout(10,8)); card.setBackground(Color.WHITE); card.setBorder(new CompoundBorder(new LineBorder(new Color(225,231,222)),new EmptyBorder(15,15,15,15)));
        JLabel name=new JLabel(plant.name); name.setFont(new Font("SansSerif",Font.BOLD,18)); name.setForeground(GREEN);
        JLabel sci=new JLabel("<html><i>"+plant.scientific+"</i> · "+plant.family+"</html>"); sci.setForeground(MUTED);
        JTextArea summary=new JTextArea(plant.description); summary.setLineWrap(true); summary.setWrapStyleWord(true); summary.setEditable(false); summary.setOpaque(false); summary.setFont(new Font("SansSerif",Font.PLAIN,13));
        JPanel head=new JPanel(); head.setOpaque(false); head.setLayout(new BoxLayout(head,BoxLayout.Y_AXIS)); head.add(name); head.add(Box.createVerticalStrut(4)); head.add(sci);
        JLabel photo = remotePlantImage(plant, 150, 125);
        photo.setBorder(new LineBorder(new Color(235,239,232)));
        card.add(photo,BorderLayout.WEST);
        card.add(head,BorderLayout.NORTH); card.add(summary,BorderLayout.CENTER);
        JPanel actions=new JPanel(new FlowLayout(FlowLayout.LEFT,7,0)); actions.setOpaque(false);
        JButton view=button("Ver ficha técnica"); view.addActionListener(e->showDetails(plant));
        JButton fav=button(favorites.contains(plant.name)?"★ Favorita":"☆ Favoritos"); fav.addActionListener(e->{ if(favorites.contains(plant.name))favorites.remove(plant.name);else favorites.add(plant.name);refreshFavorites();showCatalog(); });
        actions.add(view); actions.add(fav); card.add(actions,BorderLayout.SOUTH); return card;
    }

    private void showDetails(Plant plant) {
        detailTitle.setText(plant.name);
        String text="Nombre científico: "+plant.scientific+"\nFamilia: "+plant.family+"\nOrigen: "+plant.origin+
            "\n\nDESCRIPCIÓN\n"+plant.description+"\n\nFICHA TÉCNICA Y CUIDADOS\nIluminación: "+plant.light+
            "\nRiego: "+plant.water+"\nSuelo: "+plant.soil+"\nClima: "+plant.climate+
            "\n\nFERTILIZACIÓN RECOMENDADA\n"+plant.fertilizer+
            "\n\nFrecuencia orientativa de riego: cada "+plant.waterDays+" día(s). Ajusta según estación, humedad, tamaño de maceta y estado del sustrato.";
        JTextArea area=new JTextArea(text); area.setEditable(false); area.setLineWrap(true); area.setWrapStyleWord(true); area.setFont(new Font("SansSerif",Font.PLAIN,15)); area.setBackground(Color.WHITE); area.setBorder(new EmptyBorder(16,18,16,18));
        JPanel panel=new JPanel(new BorderLayout(8,8)); panel.setBackground(BG);
        JPanel top = new JPanel(new BorderLayout(10,5)); top.setBackground(Color.WHITE);
        top.add(remotePlantImage(plant, 210, 155), BorderLayout.WEST);
        JLabel heading = new JLabel("FICHA BOTÁNICA · " + plant.name);
        heading.setFont(new Font("SansSerif",Font.BOLD,16)); heading.setForeground(GREEN);
        top.add(heading, BorderLayout.CENTER);
        panel.add(top,BorderLayout.NORTH); panel.add(new JScrollPane(area),BorderLayout.CENTER);
        JPanel buttons=new JPanel(new FlowLayout(FlowLayout.RIGHT)); JButton fav=button(favorites.contains(plant.name)?"Quitar favorito":"Agregar a favoritos"); fav.addActionListener(e->{if(favorites.contains(plant.name))favorites.remove(plant.name);else favorites.add(plant.name);refreshFavorites();});
        JButton buy=button("Consultar opciones de compra"); buy.addActionListener(e->openUrl(plant.purchaseUrl)); JButton close=button("Cerrar"); close.addActionListener(e->{});
        buttons.add(fav);buttons.add(buy);buttons.add(close);panel.add(buttons,BorderLayout.SOUTH);
        JOptionPane.showMessageDialog(this,panel,"VERDÉA | "+plant.name,JOptionPane.PLAIN_MESSAGE);
    }

    private JLabel remotePlantImage(Plant plant, int width, int height) {
        JLabel label = new JLabel("Cargando foto...", SwingConstants.CENTER);
        label.setPreferredSize(new Dimension(width, height));
        label.setOpaque(true);
        label.setBackground(new Color(242, 246, 239));
        label.setForeground(MUTED);

        // Carga la imagen en segundo plano para que la interfaz no se congele.
        new SwingWorker<ImageIcon, Void>() {
            @Override
            protected ImageIcon doInBackground() throws Exception {
                URLConnection connection = new java.net.URL(plant.imageUrl).openConnection();
                connection.setRequestProperty("User-Agent", "Mozilla/5.0 VERDEA plant encyclopedia");
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(15000);
                try (java.io.InputStream input = connection.getInputStream()) {
                    BufferedImage image = ImageIO.read(input);
                    if (image == null) return null;
                    Image scaled = image.getScaledInstance(width, height, Image.SCALE_SMOOTH);
                    return new ImageIcon(scaled);
                }
            }

            @Override
            protected void done() {
                try {
                    ImageIcon icon = get();
                    if (icon != null) {
                        label.setText("");
                        label.setIcon(icon);
                    } else {
                        label.setText("Foto no disponible");
                    }
                } catch (Exception ex) {
                    label.setText("Foto no disponible");
                }
            }
        }.execute();
        return label;
    }

    private void choosePhoto() {
        JFileChooser chooser=new JFileChooser(); chooser.setDialogTitle("Selecciona una fotografía de tu planta"); chooser.setFileFilter(new FileNameExtensionFilter("Imágenes (JPG, PNG, JPEG, WEBP)","jpg","jpeg","png","webp"));
        if(chooser.showOpenDialog(this)==JFileChooser.APPROVE_OPTION){ selectedPhoto=chooser.getSelectedFile(); photoFileLabel.setText(selectedPhoto.getName());
            ImageIcon icon=new ImageIcon(selectedPhoto.getAbsolutePath()); Image scaled=icon.getImage().getScaledInstance(360,250,Image.SCALE_SMOOTH); photoPreview.setText(""); photoPreview.setIcon(new ImageIcon(scaled)); }
    }

    private void refreshFavorites(){ favoriteModel.clear(); for(String s:favorites)favoriteModel.addElement(s); }
    private void refreshCalendar(){ calendarModel.clear(); List<Map.Entry<String,LocalDate>> entries=new ArrayList<>(wateringDates.entrySet()); entries.sort(Map.Entry.comparingByValue()); DateTimeFormatter fmt=DateTimeFormatter.ofPattern("dd/MM/yyyy"); for(Map.Entry<String,LocalDate> e:entries)calendarModel.addElement(e.getKey()+" — "+e.getValue().format(fmt)); }
    private Plant findPlant(String name){ if(name==null)return null; for(Plant p:plants)if(p.name.equals(name))return p; return null; }
    private JButton button(String text){ JButton b=new JButton(text); b.setFont(new Font("SansSerif",Font.BOLD,12)); b.setBackground(GREEN); b.setForeground(Color.WHITE); b.setOpaque(true); b.setFocusPainted(false); b.setBorder(new EmptyBorder(9,13,9,13)); b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); return b; }
    private JButton linkButton(String text,String url){ JButton b=button(text); b.addActionListener(e->openUrl(url)); return b; }
    private void openUrl(String url){ try{ if(Desktop.isDesktopSupported())Desktop.getDesktop().browse(new URI(url)); else JOptionPane.showMessageDialog(this,"Abre este enlace en tu navegador:\n"+url); }catch(Exception ex){JOptionPane.showMessageDialog(this,"No se pudo abrir el enlace:\n"+url);}}

    public static void main(String[] args){ SwingUtilities.invokeLater(()->new VerdeaApp().setVisible(true)); }
}
