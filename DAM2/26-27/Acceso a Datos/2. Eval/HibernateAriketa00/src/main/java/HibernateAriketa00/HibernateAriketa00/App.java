package HibernateAriketa00.HibernateAriketa00;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class App {
    public static void main(String[] args) {
        // 1. Inicializar SessionFactory
        SessionFactory factory = new Configuration()
                .configure("hibernate.cfg.xml")
                .addAnnotatedClass(Producto.class)
                .buildSessionFactory();

        try (Session session = factory.openSession()) {
            
            // --- CREAR (INSERT) ---
            session.beginTransaction();
            Producto nuevo = new Producto("Teclado Mecánico", 85.50);
            session.persist(nuevo); // Antes se usaba save()
            session.getTransaction().commit();

            // --- LEER (SELECT por ID) ---
            Producto encontrado = session.get(Producto.class, nuevo.getId());
            System.out.println("Producto: " + encontrado.getNombre());

            // --- ACTUALIZAR (UPDATE) ---
            session.beginTransaction();
            encontrado.setPrecio(79.99);
            session.merge(encontrado); // Antes se usaba update()
            session.getTransaction().commit();

            // --- BORRAR (DELETE) ---
            session.beginTransaction();
            session.remove(encontrado); // Antes se usaba delete()
            session.getTransaction().commit();

        } finally {
            factory.close();
        }
    }
}
