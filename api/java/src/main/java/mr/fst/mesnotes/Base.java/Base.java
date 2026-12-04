package mr.fst.mesnotes;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

@WebListener
public class Base implements ServletContextListener {

    // دالة لإنشاء الاتصال بقاعدة البيانات H2 في الذاكرة
    public static Connection connexion() throws SQLException {
        return DriverManager.getConnection("jdbc:h2:mem:mesnotes;DB_CLOSE_DELAY=-1", "sa", "");
    }

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        // هنا يتم كتابة وتنفيذ أوامر SQL التي سألت عنها خطوة بخطوة:
        try (Connection conn = connexion();
             Statement stmt = conn.createStatement()) {

            // 1. إنشاء جدول المواد (matiere)
            stmt.execute("CREATE TABLE matiere (id INT PRIMARY KEY, intitule VARCHAR(80), coefficient INT)");

            // 2. إنشاء جدول النقاط (note)
            stmt.execute("CREATE TABLE note (id INT AUTO_INCREMENT PRIMARY KEY, etudiant_id INT, matiere_id INT, valeur DECIMAL(4,2), commentaire VARCHAR(500))");

            // 3. إدخال بيانات المواد
            stmt.execute("INSERT INTO matiere VALUES " +
                    "(1, 'Développement web et mobile', 3), " +
                    "(2, 'Cryptographie appliquée', 3), " +
                    "(3, 'Sécurité des réseaux', 2), " +
                    "(4, 'Sécurité des systèmes', 2), " +
                    "(5, 'Anglais technique', 1)");

            // 4. إدخال بيانات النقاط الأولية
            stmt.execute("INSERT INTO note (etudiant_id, matiere_id, valeur, commentaire) VALUES " +
                    "(3, 1, 15.5, 'Bon travail'), " +
                    "(3, 2, 9, 'À revoir'), " +
                    "(4, 1, 12, ''), " +
                    "(4, 3, 17, 'Très bien'), " +
                    "(5, 2, 8.5, 'Absent au TP')");

            System.out.println("[Base] prête");

        } catch (SQLException e) {
            // تحويل أي خطأ SQL إلى RuntimeException كما يطلب الـ TP
            throw new RuntimeException(e);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        // يُترك فارغاً عند إغلاق التطبيق
    }
}
