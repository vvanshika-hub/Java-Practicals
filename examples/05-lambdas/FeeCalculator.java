public class FeeCalculator {
    @FunctionalInterface
    interface FeeRule {
        int amountDue(int fee);
    }

    static int lateRegistration(int fee) {
        return fee + 100;
    }

    static void printFee(String category, int fee, FeeRule rule) {
        System.out.println(category + ": Rs. " + rule.amountDue(fee));
    }

    public static void main(String[] args) {
        int workshopFee = 500;
        FeeRule earlyBird = fee -> fee - fee / 5;

        printFee("Regular", workshopFee, fee -> fee);
        printFee("Early bird", workshopFee, earlyBird);
        printFee("Late registration", workshopFee, FeeCalculator::lateRegistration);
    }
}
