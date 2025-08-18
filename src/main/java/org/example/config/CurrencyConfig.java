package org.example.config;

import org.springframework.context.annotation.Configuration;

import java.text.NumberFormat;
import java.util.Locale;

@Configuration
public class CurrencyConfig {
    
    /**
     * Formate un montant en FCFA selon les standards sénégalais
     */
    public static String formatFCFA(double amount) {
        NumberFormat formatter = NumberFormat.getNumberInstance(Locale.FRANCE);
        return formatter.format(amount) + " FCFA";
    }
    
    /**
     * Formate un montant en FCFA de manière compacte (K pour milliers, M pour millions)
     */
    public static String formatFCFACompact(double amount) {
        if (amount >= 1_000_000) {
            return String.format("%.1fM FCFA", amount / 1_000_000);
        } else if (amount >= 1_000) {
            return String.format("%.0fK FCFA", amount / 1_000);
        } else {
            return formatFCFA(amount);
        }
    }
}