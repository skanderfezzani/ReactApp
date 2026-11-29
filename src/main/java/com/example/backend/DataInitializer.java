package com.example.backend;

import com.example.backend.entity.*;
import com.example.backend.repository.CommentRepository;
import com.example.backend.repository.CourseDocumentRepository;
import com.example.backend.repository.PostRepository;
import com.example.backend.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * DataInitializer — initialise la base de données au démarrage avec des données réalistes :
 * - Comptes prédéfinis : Admin, Enseignants, Étudiants
 * - Publications académiques
 * - Échanges et commentaires
 * - Documents pédagogiques de référence
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final CourseDocumentRepository documentRepository;

    public DataInitializer(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            PostRepository postRepository,
            CommentRepository commentRepository,
            CourseDocumentRepository documentRepository
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.postRepository = postRepository;
        this.commentRepository = commentRepository;
        this.documentRepository = documentRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        // 1. Initialiser le compte Administrateur
        String adminEmail = "admin@iset.tn";
        Admin admin;
        if (!userRepository.existsByEmail(adminEmail)) {
            admin = new Admin(
                    "Direction des Études ISET",
                    adminEmail,
                    passwordEncoder.encode("admin123")
            );
            userRepository.save(admin);
        } else {
            admin = (Admin) userRepository.findByEmail(adminEmail).orElse(null);
        }

        // 2. Initialiser des comptes Enseignants
        String prof1Email = "sonia@iset.tn";
        Prof prof1;
        if (!userRepository.existsByEmail(prof1Email)) {
            prof1 = new Prof(
                    "Mme Sonia Professeur",
                    prof1Email,
                    passwordEncoder.encode("pass123")
            );
            userRepository.save(prof1);
        } else {
            prof1 = (Prof) userRepository.findByEmail(prof1Email).orElse(null);
        }

        String prof2Email = "skander@iset.tn";
        Prof prof2;
        if (!userRepository.existsByEmail(prof2Email)) {
            prof2 = new Prof(
                    "M. Skander Fazzeni",
                    prof2Email,
                    passwordEncoder.encode("pass123")
            );
            userRepository.save(prof2);
        } else {
            prof2 = (Prof) userRepository.findByEmail(prof2Email).orElse(null);
        }

        // 3. Initialiser des comptes Étudiants
        String student1Email = "sami@iset.tn";
        Student student1;
        if (!userRepository.existsByEmail(student1Email)) {
            student1 = new Student(
                    "Sami Ben Salem",
                    student1Email,
                    passwordEncoder.encode("pass123")
            );
            userRepository.save(student1);
        } else {
            student1 = (Student) userRepository.findByEmail(student1Email).orElse(null);
        }

        String student2Email = "jesser@iset.tn";
        Student student2;
        if (!userRepository.existsByEmail(student2Email)) {
            student2 = new Student(
                    "Jesser Jbeli",
                    student2Email,
                    passwordEncoder.encode("pass123")
            );
            userRepository.save(student2);
        } else {
            student2 = (Student) userRepository.findByEmail(student2Email).orElse(null);
        }

        // 4. Initialiser des publications enrichies si peu de posts
        if (postRepository.count() <= 1 && prof1 != null && student1 != null) {
            // Post 1 : Annonce des examens (Prof 1)
            Post post1 = new Post();
            post1.setTitle("Calendrier prévisionnel des évaluations et examens semestriels");
            post1.setContent("Chers étudiants, le calendrier prévisionnel des examens et épreuves pratiques de la session principale a été arrêté par le conseil pédagogique. Merci de consulter régulièrement vos plannings de révision et de préparer les séances de rattrapage le cas échéant.");
            post1.setCategory("Général");
            post1.setAuthor(prof1);
            Post savedPost1 = postRepository.save(post1);

            // Commentaires sous le post 1
            Comment c1 = new Comment();
            c1.setContent("Bonjour Madame, est-ce que les rattrapages auront lieu avant les soutenances de stage ?");
            c1.setAuthor(student1);
            c1.setPost(savedPost1);
            commentRepository.save(c1);

            Comment c2 = new Comment();
            c2.setContent("Bonjour Sami, oui exactement. Un communiqué détaillé avec les horaires par groupe sera affiché dès vendredi.");
            c2.setAuthor(prof1);
            c2.setPost(savedPost1);
            commentRepository.save(c2);

            // Post 2 : Consignes TP Web (Prof 2)
            if (prof2 != null) {
                Post post2 = new Post();
                post2.setTitle("Consignes et grille d'évaluation pour le mini-projet de développement Web");
                post2.setContent("Le cahier des charges du mini-projet d'intégration Web est désormais consultable dans l'onglet des documents pédagogiques. Les projets doivent être remis sous forme d'un dépôt GitHub accompagné du rapport technique synthétique.");
                post2.setCategory("Développement Web");
                post2.setAuthor(prof2);
                Post savedPost2 = postRepository.save(post2);

                Comment c3 = new Comment();
                c3.setContent("Bonjour Monsieur, la soutenance orale se déroulera-t-elle en binôme ou individuellement ?");
                c3.setAuthor(student2 != null ? student2 : student1);
                c3.setPost(savedPost2);
                commentRepository.save(c3);

                Comment c4 = new Comment();
                c4.setContent("Les soutenances s'effectueront par binôme avec 15 minutes de démonstration par groupe.");
                c4.setAuthor(prof2);
                c4.setPost(savedPost2);
                commentRepository.save(c4);
            }

            // Post 3 : Publication étudiante (Sami)
            Post post3 = new Post();
            post3.setTitle("Recherche de coéquipiers pour le projet tutoré de fin d'études");
            post3.setContent("Bonjour à tous les étudiants de la filière informatique, je recherche un coéquipier motivé pour travailler sur un sujet orienté conception d'architectures distribuées et développement d'APIs sécurisées. N'hésitez pas à me contacter par message ou commentaire.");
            post3.setCategory("Architecture des Systèmes");
            post3.setAuthor(student1);
            postRepository.save(post3);
        }

        // 5. Initialiser des documents de cours riches si peu de documents
        if (documentRepository.count() <= 1 && prof1 != null) {
            CourseDocument doc1 = new CourseDocument();
            doc1.setTitle("Support de cours complet - Conception des Services Web et REST");
            doc1.setDescription("Polycopié complet présentant les protocoles HTTP, la modélisation des ressources URI et les principes architecturaux REST.");
            doc1.setModuleName("Services Web");
            doc1.setFileUrl("https://spring.io/guides/gs/rest-service/");
            doc1.setUploadedBy(prof1);
            documentRepository.save(doc1);

            CourseDocument doc2 = new CourseDocument();
            doc2.setTitle("Travaux Pratiques N°1 - Sécurisation par jetons d'accès JWT");
            doc2.setDescription("Énoncé des exercices pratiques : génération de tokens cryptographiques, configuration des filtres de sécurité et protection des routes.");
            doc2.setModuleName("Sécurité des Systèmes");
            doc2.setFileUrl("https://jwt.io/introduction");
            doc2.setUploadedBy(prof1);
            documentRepository.save(doc2);

            CourseDocument doc3 = new CourseDocument();
            doc3.setTitle("Guide de bonnes pratiques - Modélisation des données relationnelles");
            doc3.setDescription("Règles de normalisation (1FN, 2FN, 3FN), intégrité référentielle et optimisation des requêtes d'accès aux tables.");
            doc3.setModuleName("Bases de Données");
            doc3.setFileUrl("https://dev.mysql.com/doc/");
            doc3.setUploadedBy(prof2 != null ? prof2 : prof1);
            documentRepository.save(doc3);

            CourseDocument doc4 = new CourseDocument();
            doc4.setTitle("Cahier des charges - Développement frontend moderne avec React");
            doc4.setDescription("Spécifications fonctionnelles et ergonomiques pour la conception d'interfaces réactives avec Axios et la gestion d'états Context API.");
            doc4.setModuleName("Technologies Web");
            doc4.setFileUrl("https://react.dev/learn");
            doc4.setUploadedBy(prof2 != null ? prof2 : prof1);
            documentRepository.save(doc4);
        }
    }
}
