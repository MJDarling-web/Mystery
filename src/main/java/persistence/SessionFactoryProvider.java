package persistence;

import org.hibernate.SessionFactory;
import org.hibernate.boot.Metadata;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;

/**
 * This file provides a SessionFactory for use with DAOs using Hibernate
 *
 * @author paulawaite
 * @version 3.0
 */
public class SessionFactoryProvider {

    private static SessionFactory sessionFactory;
    private static StandardServiceRegistry registry;

    public static void createSessionFactory() {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("PostgreSQL JDBC driver not found in classpath", e);
        }

        // Create registry
        StandardServiceRegistryBuilder builder = new StandardServiceRegistryBuilder().configure();
        builder.applySetting("hibernate.connection.driver_class", "org.postgresql.Driver");
        applyDatabaseEnvironment(builder, "hibernate.connection.url", "MYSTERY_DB_URL");
        applyDatabaseEnvironment(builder, "hibernate.connection.username", "MYSTERY_DB_USERNAME");
        applyDatabaseEnvironment(builder, "hibernate.connection.password", "MYSTERY_DB_PASSWORD");
        registry = builder.build();

        // Create MetadataSources
        MetadataSources sources = new MetadataSources(registry);

        // Create Metadata
        Metadata metadata = sources.getMetadataBuilder().build();

        // Create SessionFactory
        sessionFactory = metadata.getSessionFactoryBuilder().build();
    }

    /**
     * Gets session factory.
     *
     * @return the session factory
     */
    public static SessionFactory getSessionFactory() {
        if (sessionFactory == null) {
            createSessionFactory();
        }
        return sessionFactory;

    }
    public static synchronized void shutdown() {
        if (sessionFactory != null) {
            sessionFactory.close(); // Releases pooled DB connections
            sessionFactory = null;
        }
        if (registry != null) {
            StandardServiceRegistryBuilder.destroy(registry);
            registry = null;
        }
    }

    private static void applyDatabaseEnvironment(StandardServiceRegistryBuilder builder,
                                                 String hibernateProperty,
                                                 String environmentVariable) {
        String value = System.getenv(environmentVariable);
        if (value == null || value.isBlank()) {
            value = System.getProperty(environmentVariable);
        }
        if (value != null && !value.isBlank()) {
            builder.applySetting(hibernateProperty, value.trim());
        }
    }


}