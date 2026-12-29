package com.pennywiseai.tracker.data.statement;
import java.math.BigDecimal;
import java.time.*;
import java.time.format.*;
import java.util.*;
import java.util.regex.*;

/** Two savings statement layouts. Reject broken balance chains before preview. */
public final class SavingsRows {
    public final String bank, suffix, details, ref;
    public final BigDecimal delta, balance;
    public final long timestamp;
    private SavingsRows(String bank,String suffix,String details,BigDecimal delta,BigDecimal balance,LocalDate date){
        this.bank=bank; this.suffix=suffix; this.details=details;
        this.delta=delta; this.balance=balance;
        timestamp=date.atStartOfDay(ZoneId.of("Asia/Kolkata")).toInstant().toEpochMilli();
        Matcher id=Pattern.compile("(?<![0-9])[0-9]{12}(?![0-9])").matcher(details);
        ref=id.find()?id.group():null;
    }
    public static boolean accepts(String text){
        return text.contains("STATEMENT OF AXIS ACCOUNT NUMBER") ||
            (text.contains("Kotak") && text.contains("Savings Account Transactions"));
    }
    public static List<SavingsRows> parse(String text){
        if(!accepts(text)) return Collections.emptyList();
        boolean axis=text.contains("STATEMENT OF AXIS ACCOUNT NUMBER");
        Matcher acct=Pattern.compile(axis?"AXIS ACCOUNT NUMBER +([0-9]{6,})":"Account No\\. +([0-9]{6,})").matcher(text);
        Matcher open=Pattern.compile("(?i)Opening Balance[ -]+([0-9,]*\\.[0-9]{2})").matcher(text);
        if(!acct.find() || !open.find()) return Collections.emptyList();
        String suffix=acct.group(1).substring(acct.group(1).length()-4);
        BigDecimal prev=new BigDecimal(open.group(1).replace(",",""));
        Pattern start=Pattern.compile(axis?"^(\\d{2}-\\d{2}-\\d{4})\\b":"^\\d+ +(\\d{2} [A-Za-z]{3} \\d{4})\\b");
        Pattern tail=Pattern.compile("(?:^| )([0-9,]+\\.\\d{2}) +(-?[0-9,]*\\.\\d{2})"+(axis?" +\\d+":"")+"$");
        DateTimeFormatter fmt=DateTimeFormatter.ofPattern(axis?"dd-MM-uuuu":"dd MMM uuuu",Locale.ENGLISH).withResolverStyle(ResolverStyle.STRICT);
        List<SavingsRows> rows=new ArrayList<>();
        LocalDate date=null;
        StringBuilder detail=new StringBuilder();
        for(String line:text.split("\\r?\\n")){
            line=line.trim();
            Matcher day=start.matcher(line);
            if(day.find() && !(axis && date!=null && tail.matcher(line).find())){
                if(date!=null) throw new IllegalArgumentException("Incomplete statement row "+rows.size()+" "+detail.toString().replaceAll("[^ .]","x"));
                date=LocalDate.parse(day.group(1),fmt);
                line=line.substring(day.end()).trim();
                detail.setLength(0);
            }
            if(date==null) continue;
            Matcher amounts=tail.matcher(line);
            if(!amounts.find()){detail.append(line).append(' ');continue;}
            BigDecimal balance=new BigDecimal(amounts.group(2).replace(",",""));
            BigDecimal delta=balance.subtract(prev);
            if(delta.abs().compareTo(new BigDecimal(amounts.group(1).replace(",","")))!=0)
                throw new IllegalArgumentException("Statement balance mismatch at row "+(rows.size()+1));
            rows.add(new SavingsRows(axis?"Axis Bank":"Kotak Bank",suffix,detail.append(line.substring(0,amounts.start())).toString().trim(),delta,balance,date));
            prev=balance;date=null;
        }
        if(date!=null) throw new IllegalArgumentException("Incomplete last row");
        return rows;
    }
}
