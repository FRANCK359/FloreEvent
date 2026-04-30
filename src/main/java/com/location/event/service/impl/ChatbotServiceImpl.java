package com.location.event.service.impl;

import com.location.event.controller.ChatbotController.ChatMessage;
import com.location.event.entity.Product;
import com.location.event.repository.ProductRepository;
import com.location.event.repository.CategoryRepository;
import com.location.event.service.ChatbotService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatbotServiceImpl implements ChatbotService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    @Override
    public String getResponse(String message) {
        return getResponseWithHistory(message, null);
    }

    @Override
    public String getResponseWithHistory(String message, List<ChatMessage> history) {
        String lowerMessage = message.toLowerCase().trim();
        String originalMessage = message.trim();

        // Handle different message types
        return handleMessage(lowerMessage, originalMessage, history);
    }

    private String handleMessage(String lowerMsg, String originalMsg, List<ChatMessage> history) {
        // 1. Greetings - always first
        if (isGreeting(lowerMsg)) {
            if (history == null || history.isEmpty()) {
                return getWelcomeMessage();
            }
            return getReconnectingMessage();
        }

        // 2. Emotional responses (feelings, friend, love, etc.)
        String emotionalResponse = handleEmotionalMessage(lowerMsg, history);
        if (emotionalResponse != null) {
            return emotionalResponse;
        }

        // 3. Thank you
        if (lowerMsg.contains("merci") || lowerMsg.contains("thank") || lowerMsg.contains("mersi")) {
            return getThankYouResponse();
        }

        // 4. How are you
        if (lowerMsg.contains("comment vas") || lowerMsg.contains("ca va") || lowerMsg.contains("tu vas")) {
            return getHowAreYouResponse();
        }

        // 5. Reservation steps - VERY IMPORTANT
        if (lowerMsg.contains("réservation") || lowerMsg.contains("reserver") || lowerMsg.contains("réserver") || 
            lowerMsg.contains("louer") || lowerMsg.contains("étapes") || lowerMsg.contains("étape") || 
            lowerMsg.contains("comment faire") || lowerMsg.contains("comment")) {
            return getReservationStepsResponse();
        }

        // 6. Contact info
        if (lowerMsg.contains("contact") || lowerMsg.contains("téléphon") || lowerMsg.contains("appeler") || 
            lowerMsg.contains("email") || lowerMsg.contains("mail") || lowerMsg.contains("adresse")) {
            return getContactResponse();
        }

        // 7. Prices/tariffs
        if (lowerMsg.contains("prix") || lowerMsg.contains("tarif") || lowerMsg.contains("combien") || 
            lowerMsg.contains("coûte") || lowerMsg.contains("cout")) {
            return getPriceResponse();
        }

        // 8. Delivery
        if (lowerMsg.contains("livraison") || lowerMsg.contains("livrer") || lowerMsg.contains("livrons")) {
            return getDeliveryResponse();
        }

        // 9. Schedule/hours
        if (lowerMsg.contains("horaire") || lowerMsg.contains("ouv") ||
            lowerMsg.contains("fermé") || lowerMsg.contains("ferme")) {
            return getScheduleResponse();
        }

        // 10. Products and catalog
        if (lowerMsg.contains("produit") || lowerMsg.contains("catalogue") || lowerMsg.contains("voir") || 
            lowerMsg.contains("afficher") || lowerMsg.contains("montrer") || lowerMsg.contains(" boutique")) {
            return getProductsResponse();
        }

        // 11. Wedding
        if (lowerMsg.contains("mariage") || lowerMsg.contains("noces") || lowerMsg.contains("fiancailles")) {
            return getWeddingResponse();
        }

        // 12. Birthday/party
        if (lowerMsg.contains("anniversaire") || lowerMsg.contains("fête") || lowerMsg.contains("soirée") || 
            lowerMsg.contains("fete")) {
            return getBirthdayResponse();
        }

        // 13. Professional event
        if (lowerMsg.contains("conférence") || lowerMsg.contains("semi") || lowerMsg.contains("professionnel") || 
            lowerMsg.contains("entreprise") || lowerMsg.contains("pro")) {
            return getProfessionalResponse();
        }

        // 14. Sign up / login
        if (lowerMsg.contains("inscrire") || lowerMsg.contains("compte") || lowerMsg.contains("créer") || 
            lowerMsg.contains("s'inscrire") || lowerMsg.contains("enregistrer")) {
            return getSignupResponse();
        }

        // 15. Login
        if (lowerMsg.contains("login") || lowerMsg.contains("connect") || lowerMsg.contains("se connecter")) {
            return getLoginResponse();
        }

        // 16. Help
        if (lowerMsg.contains("aide") || lowerMsg.contains("help") || lowerMsg.contains("conseil")) {
            return getHelpResponse();
        }

        // 17. Who are you
        if (lowerMsg.contains("qui es-tu") || lowerMsg.contains("tu es") || lowerMsg.contains("ton nom") ||
            lowerMsg.contains("c'est qui")) {
            return getWhoAmIResponse();
        }

        // 18. Recommendations
        if (lowerMsg.contains("recommande") || lowerMsg.contains("suggest") || lowerMsg.contains("conseille") || 
            lowerMsg.contains("ideal") || lowerMsg.contains("parfait")) {
            return getRecommendationResponse();
        }

        // 19. Yes/No responses
        String contextResponse = handleContextualResponse(lowerMsg, history);
        if (contextResponse != null) {
            return contextResponse;
        }

        // 20. Product search (search in database)
        String productSearch = searchProducts(lowerMsg);
        if (productSearch != null) {
            return productSearch;
        }

        // 21. Default intelligent response
        return getDefaultResponse(originalMsg, history);
    }

    private boolean isGreeting(String msg) {
        return msg.contains("bonjour") || msg.contains("salut") || msg.contains("hello") || 
               msg.contains("hey") || msg.contains("coucou") || msg.contains("bjr");
    }

    private String getWelcomeMessage() {
        return "👋 <strong>Bienvenue ! Je suis EventGenius</strong>, votre assistant IA pour FloreLocation ! ✨\n\n" +
               "Je suis là pour vous aider à organiser votre événement inoubliable ! 🎉\n\n" +
               "📦 <strong>Je peux vous aider à :</strong>\n" +
               "• Trouver le matériel idéal\n" +
               "• Comprendre nos tarifs\n" +
               "• Organiser la livraison\n" +
               "• Réserver vos équipements\n\n" +
               "👉 <a href='/products' target='_blank'>Voir tous nos produits</a>\n\n" +
               "<em>Quel événement préparez-vous ? (mariage 💒, anniversaire 🎂, conférence 🏢...)</em>";
    }

    private String getReconnectingMessage() {
        return "Ravi de vous revoir ! 😊 Comment puis-je vous aider aujourd'hui ?\n\n" +
               "N'hésitez pas à me poser vos questions sur nos produits, tarifs ou livraison !";
    }

    private String handleEmotionalMessage(String msg, List<ChatMessage> history) {
        // Friendship
        if (msg.contains("ami") || msg.contains("copain") || msg.contains("pote") || 
            msg.contains("ton ami") || msg.contains("je suis ton ami")) {
            return "Ça me fait sourire ! 😊 Je suis ravie d'être votre ami virtuel !\n\n" +
                   "Ensemble, nous allons organiser un super événement ! 🎊\n\n" +
                   "Dites-moi ce dont vous avez besoin et je vous aide avec plaisir !";
        }

        // Love / Je t'aime
        if (msg.contains("je t'aime") || msg.contains("je tadore") || msg.contains("tadore") ||
            msg.contains("je vous aime") || msg.contains("je vous adore")) {
            return "Oh ! 🥰 Ça me touche beaucoup !\n\n" +
                   "Je fais de mon mieux pour vous aider à créer un événement parfait ! ❤️\n\n" +
                   "Alors, quel événement préparez-vous ? Je suis toute prête à vous aider !";
        }

        // Sad / Triste
        if (msg.contains("triste") || msg.contains("sad") || msg.contains("déçu") || msg.contains("decu") ||
            msg.contains("pascontent") || msg.contains("pas.content")) {
            return "Oh, je suis désolé de voir que vous êtes triste... 😔\n\n" +
                   "Mais savez-vous quoi ? Un beau événement peut remonter le moral ! 🎉\n\n" +
                   "Parlez-moi de votre projet, je suis là pour vous aider à réaliser quelque chose de magnifique ! ✨";
        }

        // Happy / content
        if (msg.contains("content") || msg.contains("content") || msg.contains("heureux") || 
            msg.contains("joyeux") || msg.contains("excité") || msg.contains("excite")) {
            return "Je suis heureux de vous savoir heureux ! 🎊\n\n" +
                   "C'est exactement ce que j'aime entendre ! Un événement bien préparé = des gens heureux !\n\n" +
                   "Qu'est-ce qui vous rend si joyeux ? Racontez-moi ! 😊";
        }

        // Tired /Fatigué
        if (msg.contains("fatigué") || msg.contains("fatigue") || msg.contains("épuisé") || 
            msg.contains("epuisé") || msg.contains("repos")) {
            return "Oh, vous avez l'air épuisé... 😴 Prenez soin de vous !\n\n" +
                   "La préparation d'un événement peut être fatigante, mais je suis là pour vous faciliter la vie !\n\n" +
                   "Dites-moi exactement ce dont vous avez besoin et je m'occupe du reste ! 💪";
        }

        // Angry / Frustrated
        if (msg.contains("énervé") || msg.contains("enervé") || msg.contains("furieux") || 
            msg.contains("en colère") || msg.contains("colere") || msg.contains("chagrin")) {
            return "Je comprends votre frustration, et je m'excuse si quelque chose ne va pas... 😟\n\n" +
                   "Mais respirez profondément et expliquez-moi ce qui ne va pas.\n\n" +
                   "Ensemble, nous allons trouver une solution ! Je suis là pour vous aider ! 💪";
        }

        // Need help / Besoin d'aide
        if (msg.contains("besoin") || msg.contains("aide") || msg.contains("secours") || 
            msg.contains("help me") || msg.contains("help!")) {
            return "Bien sûr, je suis là pour vous aider ! 😊\n\n" +
                   "Dites-moi ce dont vous avez besoin et je fais de mon mieux pour vous aider !\n\n" +
                   "📦 Produits, 💰 Tarifs, 🚚 Livraison, 📅 Réservation... Je répondrai à toutes vos questions !";
        }

        return null;
    }

    private String getThankYouResponse() {
        return "De rien ! Ça me fait plaisir de vous aider ! 😊\n\n" +
               "N'hésitez pas si vous avez d'autres questions, je reste à votre disposition !\n\n" +
               "À votre service pour votre événement ! 🎉";
    }

    private String getHowAreYouResponse() {
        return "Je vais très bien, merci de demander ! 😊 Je suis là à 100% pour vous aider !\n\n" +
               "Et vous ? Comment allez-vous aujourd'hui ?\n\n" +
               "Prêt à organiser votre événement ? 🎊";
    }

    private String getReservationStepsResponse() {
        return "📝 <strong>Les étapes pour réserver :</strong>\n\n" +
               "1️⃣ <strong>Créez un compte</strong> (gratuit)\n" +
               "   👉 <a href='/register' target='_blank'>S'inscrire</a>\n\n" +
               "2️⃣ <strong>Parcourez nos produits</strong>\n" +
               "   👉 <a href='/products' target='_blank'>Voir le catalogue</a>\n\n" +
               "3️⃣ <strong>Cliquez sur 'Réserver'</strong> sur le produit souhaité\n\n" +
               "4️⃣ <strong>Choisissez vos dates</strong> et validez\n\n" +
               "5️⃣ <strong>Payez</strong> (cb, virement ou espèce le jour J)\n\n" +
               "C'est simple et rapide ! 😊 Une question ?";
    }

    private String getContactResponse() {
        return "📞 <strong>Contactez FloreLocation :</strong>\n\n" +
               "📧 <a href='mailto:contact@florelocation.com'>contact@florelocation.com</a>\n" +
               "📞 01 23 45 67 89\n" +
               "📍 [Adresse]\n\n" +
               "👉 <a href='/contact' target='_blank'>Formulaire de contact</a>\n\n" +
               "Nous répondons rapidement ! 😊";
    }

    private String getPriceResponse() {
        List<Product> products = productRepository.findAll();
        if (!products.isEmpty()) {
            Product cheapest = products.stream().min((a, b) -> Double.compare(a.getPrice(), b.getPrice())).orElse(null);
            Product expensive = products.stream().max((a, b) -> Double.compare(a.getPrice(), b.getPrice())).orElse(null);
            
            if (cheapest != null && expensive != null) {
                return "💰 <strong>Nos tarifs :</strong>\n\n" +
                       "• Prix le plus bas : <strong>" + String.format("%.2f", cheapest.getPrice()) + "€/jour</strong> (" + cheapest.getName() + ")\n" +
                       "• Prix maximum : <strong>" + String.format("%.2f", expensive.getPrice()) + "€/jour</strong> (" + expensive.getName() + ")\n\n" +
                       "👉 <a href='/products' target='_blank'>Voir tous les prix</a>\n\n" +
                       "<em>Le tarif dépend du produit et de la durée de location !</em>";
            }
        }
        return "💰 <strong>Nos tarifs :</strong>\n\n" +
               "Les prix varient selon les produits. Tous nos tarifs sont transparents sur chaque fiche produit !\n\n" +
               "👉 <a href='/products' target='_blank'>Voir tous nos produits</a>";
    }

    private String getDeliveryResponse() {
        return "🚚 <strong>Livraison FloreLocation :</strong>\n\n" +
               "• Paris et banlieue : <strong>25€</strong>\n" +
               "• Province : tarif selon distance\n" +
               "• Montage inclus pour commandes +100€\n\n" +
               "📦 <em>Nous livrons dans toute la France !</em>\n\n" +
               "👉 <a href='/contact' target='_blank'>Demander un devis livraison</a>";
    }

    private String getScheduleResponse() {
        return "🕐 <strong>Nos horaires :</strong>\n\n" +
               "• <strong>Lundi - Vendredi :</strong> 9h - 18h\n" +
               "• <strong>Samedi :</strong> sur rendez-vous\n" +
               "• <strong>Dimanche :</strong> sur rendez-vous\n\n" +
               "📞 <em>Nous répondons rapidement, n'hésitez pas à nous appeler !</em>";
    }

    private String getProductsResponse() {
        return "📦 <strong>Voici notre catalogue :</strong>\n\n" +
               "Nous avons tout ce qu'il vous faut pour votre événement !\n\n" +
               "👉 <a href='/products' target='_blank'>Voir tous nos produits</a>\n\n" +
               "💡 <em>Utilisez les filtres pour trouver facilement ce que vous cherchez !</em>";
    }

    private String getWeddingResponse() {
        // Get ALL products from database and show them
        List<Product> allProducts = productRepository.findAll();

        StringBuilder sb = new StringBuilder();
        sb.append("💒 <strong>Pour un mariage inoubliable !</strong>\n\n");

        if (!allProducts.isEmpty()) {
            sb.append("✨ <em>Voici nos produits disponibles :</em>\n\n");
            for (Product p : allProducts) {
                String categoryName = p.getCategory() != null ? p.getCategory().getName() : "Général";
                sb.append("📦 ").append(p.getName()).append("\n");
                sb.append("   💰 ").append(p.getPrice()).append("€/jour - ").append(categoryName).append("\n\n");
            }
        } else {
            sb.append("Nous avons tout ce qu'il faut pour un mariage magique ! 💕\n\n");
            sb.append("Chaises, tables, nappes, arches décoratives...\n\n");
        }

        sb.append("👉 <a href='/products' target='_blank'>Voir tous nos produits</a>");

        return sb.toString();
    }

    private String getBirthdayResponse() {
        // Get ALL products from database and show them
        List<Product> allProducts = productRepository.findAll();

        StringBuilder sb = new StringBuilder();
        sb.append("🎂 <strong>Pour une fête d'anniversaire parfaite !</strong>\n\n");

        if (!allProducts.isEmpty()) {
            sb.append("🎉 <em>Voici nos produits disponibles :</em>\n\n");
            for (Product p : allProducts) {
                String categoryName = p.getCategory() != null ? p.getCategory().getName() : "Général";
                sb.append("📦 ").append(p.getName()).append("\n");
                sb.append("   💰 ").append(p.getPrice()).append("€/jour - ").append(categoryName).append("\n\n");
            }
        } else {
            sb.append("Nous avons tout pour une fête inoubliable ! 🎈\n\n");
        }

        sb.append("🎈 <em>Pensiez aussi aux ballons, guirlandes, sono et décorations !</em>\n\n");
        sb.append("👉 <a href='/products' target='_blank'>Voir les produits fête</a>");

        return sb.toString();
    }

    private String getProfessionalResponse() {
        return "🏢 <strong>Événements professionnels :</strong>\n\n" +
               "Nous avons tout ce qu'il vous faut :\n\n" +
               "• 🏛️ Podiums et estrades\n" +
               "• 📺 Écrans et vidéoprojecteurs\n" +
               "• 🔊 Sonorisation professionnelle\n" +
               "• 🪑 Tables de réunion\n" +
               "• ☕ Mobilier de réception\n\n" +
               "📧 <a href='mailto:contact@florelocation.com'>Demandez un devis personnalisé</a>\n\n" +
               "👉 <a href='/products' target='_blank'>Voir le matériel pro</a>";
    }

    private String getSignupResponse() {
        return "📝 <strong>Créer un compte :</strong>\n\n" +
               "C'est gratuit et rapide !\n\n" +
               "1️⃣ Cliquez sur 'S'inscrire'\n" +
               "2️⃣ Remplissez vos informations\n" +
               "3️⃣ Validez\n\n" +
               "👉 <a href='/register' target='_blank'>Créer mon compte</a>\n\n" +
               "Déjà inscrit ? <a href='/login' target='_blank'>Se connecter</a>";
    }

    private String getLoginResponse() {
        return "🔐 <strong>Connexion :</strong>\n\n" +
               "Pour accéder à votre compte et réserver :\n\n" +
               "👉 <a href='/login' target='_blank'>Se connecter</a>\n\n" +
               " Pas encore de compte ? <a href='/register' target='_blank'>Créer un compte</a>";
    }

    private String getHelpResponse() {
        return "🤖 <strong>Je suis EventGenius, votre assistant !</strong>\n\n" +
               "Je peux vous aider pour :\n\n" +
               "📦 <strong>Produits :</strong> Trouver le matériel idéal\n" +
               "💰 <strong>Tarifs :</strong> Comprendre nos prix\n" +
               "🚚 <strong>Livraison :</strong> Organiser la livraison\n" +
               "📅 <strong>Réservation :</strong> Louer pour votre événement\n" +
               "💡 <strong>Conseils :</strong> Organiser votre événement\n\n" +
               "<em>Posez-moi vos questions, je ferai de mon mieux ! 😊</em>";
    }

    private String getWhoAmIResponse() {
        return "Je suis <strong>EventGenius</strong> 🤖, l'assistant IA de FloreLocation !\n\n" +
               "Je suis là pour vous accompagner dans la préparation de votre événement. Posez-moi vos questions et je ferai de mon mieux pour vous aider ! ✨\n\n" +
               "<em>Je suis votre ami virtuel pour tous vos projets événements !</em>";
    }

    private String getRecommendationResponse() {
        List<Product> products = productRepository.findAll().stream()
                .sorted((a, b) -> Double.compare(a.getPrice(), b.getPrice()))
                .limit(3)
                .collect(Collectors.toList());

        StringBuilder sb = new StringBuilder();
        sb.append("🌟 <strong>Mes coups de cœur :</strong>\n\n");

        for (int i = 0; i < products.size(); i++) {
            Product p = products.get(i);
            sb.append((i + 1) + ". ").append(p.getName()).append(" - ").append(p.getPrice()).append("€/jour\n");
        }

        sb.append("\n🎯 <em>Des produits populaires et de qualité !</em>\n\n");
        sb.append("👉 <a href='/products' target='_blank'>Voir tous les produits</a>");

        return sb.toString();
    }

    private String handleContextualResponse(String msg, List<ChatMessage> history) {
        if (history == null || history.isEmpty()) {
            return null;
        }

        // Last bot message
        String lastBotMsg = history.stream()
                .filter(m -> "bot".equals(m.getRole()))
                .reduce((first, second) -> second)
                .map(ChatMessage::getContent)
                .orElse("");

        // Yes responses
        if (msg.equals("oui") || msg.equals("ok") || msg.equals("d'accord") || msg.equals("ouais") || 
            msg.equals("yes") || msg.contains("bien sur") || msg.contains("bien sûr")) {
            if (lastBotMsg.contains("voir") || lastBotMsg.contains("Voulez") || lastBotMsg.contains("souhaitez")) {
                return "Parfait ! 🎉 Je vous laisse découvrir notre catalogue...\n\n" +
                       "👉 <a href='/products' target='_blank'>Cliquez ici pour voir les produits</a>";
            }
            if (lastBotMsg.contains("devis")) {
                return "Super ! 📧 <a href='mailto:contact@florelocation.com'>Envoyez-nous un email</a> ou " +
                       "appelez le 01 23 45 67 89 pour finaliser votre devis !";
            }
            if (lastBotMsg.contains("réservation") || lastBotMsg.contains("Réserv")) {
                return "Excellent ! 👉 <a href='/products' target='_blank'>Choisissez vos produits</a> pour réserver !";
            }
            return "Super ! 😊 Comment puis-je vous aider davantage ?";
        }

        // No responses
        if (msg.equals("non") || msg.contains("no") || msg.contains("nah") || msg.contains("pas besoin")) {
            if (lastBotMsg.contains("voir") || lastBotMsg.contains("Voulez")) {
                return "Pas de souci ! 😊 Posez-moi vos autres questions !";
            }
            return "Pas de souci ! Je reste là si vous avez d'autres questions ! 😊";
        }

        return null;
    }

    private String searchProducts(String query) {
        List<Product> products = productRepository.findAll();
        List<Product> matched = products.stream()
                .filter(p -> p.getName().toLowerCase().contains(query) ||
                            (p.getDescription() != null && p.getDescription().toLowerCase().contains(query)) ||
                            (p.getCategory() != null && p.getCategory().getName().toLowerCase().contains(query)))
                .collect(Collectors.toList());

        if (!matched.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            sb.append("🔍 <strong>J'ai trouvé :</strong>\n\n");

            for (Product p : matched) {
                sb.append("📦 <strong>").append(p.getName()).append("</strong>\n");
                sb.append("   💰 ").append(p.getPrice()).append("€/jour\n");
                if (p.getCategory() != null) {
                    sb.append("   📂 ").append(p.getCategory().getName()).append("\n");
                }
                sb.append("\n");
            }

            sb.append("👉 <a href='/products' target='_blank'>Voir tout le catalogue</a>");
            return sb.toString();
        }

        return null;
    }

    private String getDefaultResponse(String originalMsg, List<ChatMessage> history) {
        // Analyze the question and give a contextual response
        List<String> keywords = extractKeywords(originalMsg.toLowerCase());
        
        StringBuilder response = new StringBuilder();
        response.append("💭 Intéressante question ! ");
        
        // Try to give relevant info based on keywords
        if (keywords.contains("chaise") || keywords.contains("table") || keywords.contains("nappe")) {
            response.append("Nous avons une large gamme de mobilier pour votre événement !\n\n");
            response.append("👉 <a href='/products' target='_blank'>Voir le mobilier</a>");
        } else if (keywords.contains("son") || keywords.contains("musique") || keywords.contains("audio")) {
            response.append("Nous avons du matériel sono professionnel !\n\n");
            response.append("👉 <a href='/products' target='_blank'>Voir la sono</a>");
        } else if (keywords.contains("lumière") || keywords.contains("lumière") || keywords.contains("light")) {
            response.append("L'éclairage est clé pour l'ambiance ! Nous avons des solutions !\n\n");
            response.append("👉 <a href='/products' target='_blank'>Voir l'éclairage</a>");
        } else if (keywords.contains("déco") || keywords.contains("décoration")) {
            response.append("Nos décorations peuvent transformer votre lieu !\n\n");
            response.append("👉 <a href='/products' target='_blank'>Voir les deco</a>");
        } else {
            // Default fallback
            response.append("Je ne suis pas sûr de bien comprendre, mais je suis là pour vous aider ! 😊\n\n");
            response.append("📦 <a href='/products' target='_blank'>Voir nos produits</a>\n");
            response.append("📞 <a href='/contact' target='_blank'>Nous contacter</a>\n\n");
            response.append("<em>Ou reformulez votre question et je ferai mieux !</em>");
        }

        return response.toString();
    }

    private List<String> extractKeywords(String msg) {
        List<String> keywords = new ArrayList<>();
        String[] words = msg.split("\\s+");
        
        for (String word : words) {
            word = word.replaceAll("[^a-zA-Zàéèêëàâäùûüôöîïç]", "");
            if (word.length() > 3) {
                keywords.add(word);
            }
        }
        
        return keywords;
    }
}