package com.pennywiseai.tracker.presentation.unrecognized;
import java.util.*;
import java.util.regex.*;

public final class BankHints {
    private static final Pattern SENDER = Pattern.compile("(?:[A-Z]{2}-)?([A-Z]{6})(?:-[A-Z])?");
    private static final Pattern WORDS = Pattern.compile("\\b(?:debited|credited|sent|spent|received|withdrawn|debit|card|upi|account|ac)\\b|a/c");
    private static final Pattern SKIP = Pattern.compile("otp|password|passcode|verification|\\bpin\\b|failed|declined|will be|scheduled|due date|reminder|unsuccessful|pending|mandate|blocked|offer|attempt|requested|processing|could not|not (?:been )?(?:debited|credited)|one.time");
    private static final Map<String,String> RULES = new HashMap<>();
    static {
        RULES.put("AXISBK a/c credited", "BANK_IN");
        RULES.put("AXISBK a/c debited upi", "BANK_OUT");
        RULES.put("AXISBK a/c debited", "BANK_OUT");
        RULES.put("SLCBNK a/c received upi", "BANK_IN");
        RULES.put("SLCBNK a/c sent upi", "BANK_OUT");
        RULES.put("SLCBNK a/c received", "BANK_IN");
        RULES.put("KOTAKB ac received upi", "BANK_IN");
        RULES.put("KOTAKB a/c sent upi", "BANK_OUT");
        RULES.put("KOTAKB a/c debited", "BANK_OUT");
    }
    public static String suggest(String sender,String body) {
        if(sender==null || body==null) return "";
        Matcher id=SENDER.matcher(sender.trim().toUpperCase(Locale.ROOT));
        String s=body.toLowerCase(Locale.ROOT).replaceAll("\\s+"," ");
        if(!id.matches() || SKIP.matcher(s).find() || !s.matches(".*(?:rs\\.?|inr|₹) *[0-9].*")) return "";
        Matcher m=WORDS.matcher(s);
        Set<String> tokens=new TreeSet<>();
        while(m.find()) tokens.add(m.group());
        String exact=RULES.get(id.group(1)+" "+String.join(" ",tokens));
        String guess=SmsHint.suggest("AX-"+id.group(1),s);
        if(s.contains("credit card") || s.contains("refund") || s.contains("revers") || s.contains("card ending") || (tokens.contains("card") && !s.contains("debit card"))) {
            if(s.contains("debit card")) return "";
            if(s.contains("refund") || s.contains("revers")) return "Possible refund or reversal";
            if(!s.contains("card")) return "";
            if(guess.equals("CARD_REPAYMENT")) return "Possible card repayment";
            if(guess.equals("CARD_CREDIT")) return "Possible card credit";
            if(guess.equals("CARD_SPEND") && tokens.contains("spent")) return "Possible card purchase";
            return "Check card activity";
        }
        if(exact!=null) return exact.equals("BANK_IN") ? "Possible bank credit" : "Possible bank debit";
        if(guess.equals("BANK_OUT") && (tokens.contains("debited") || s.contains("debit card") && tokens.contains("spent"))) return "Possible bank debit";
        if(guess.equals("BANK_IN") && (tokens.contains("received") || tokens.contains("credited"))) return "Possible bank credit";
        return "";
    }
}
