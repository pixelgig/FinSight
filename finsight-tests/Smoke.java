import com.pennywiseai.tracker.presentation.unrecognized.BankHints;
import com.pennywiseai.tracker.data.statement.SavingsRows;
class Smoke {
    static int count;
    static void check(boolean ok){if(!ok)throw new AssertionError(count); count++;}
    public static void main(String[] args){
        String[] cases={"AXISBK INR 100 credited A/C","AXISBK INR 100 debited A/C UPI","AXISBK INR 100 debited A/C","SLCBNK Rs.100 received A/C UPI","SLCBNK Rs.100 sent from A/C UPI","SLCBNK Rs.100 received A/C","KOTAKB Rs.100 received AC UPI","KOTAKB Rs.100 sent from A/C UPI","KOTAKB Rs.100 debited A/C"};
        for(String c:cases){
            String sender="AX-"+c.substring(0,6)+"-S";
            check(BankHints.suggest(sender,c).equals(c.contains("received")||c.contains("credited")?"Possible bank credit":"Possible bank debit"));
            check(BankHints.suggest(sender,c+" failed").isEmpty());
            check(BankHints.suggest(sender,"OTP "+c).isEmpty());
        }
        check(!BankHints.suggest("VA-SLCBNK-S","Rs. 200 spent on your credit card").contains("bank"));
        check(BankHints.suggest("OTHER","INR 200 debited A/C").isEmpty());
        String header="STATEMENT OF AXIS ACCOUNT NUMBER 00000000\nOpening Balance .00\n";
        check(SavingsRows.parse(header+"01-01-2026\nDeposit 100.00 100.00 1").size()==1);
        try{ SavingsRows.parse(header+"01-01-2026\nDeposit 100.00 80.00 1");throw new AssertionError(); }
        catch(IllegalArgumentException expected){count++;}
        System.out.println(count+" checks passed");
    }
}
