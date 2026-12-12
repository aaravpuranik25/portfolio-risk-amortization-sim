import java.util.ArrayList;
import java.util.Scanner;

class Asset {
    private String name;
    private double initialValue;
    private double annualReturnRate; // e.g., 0.08 for 8%
    private double volatility;       // e.g., 0.15 for 15% std dev

    public Asset(String name, double initialValue, double annualReturnRate, double volatility) {
        this.name = name;
        this.initialValue = initialValue;
        this.annualReturnRate = annualReturnRate;
        this.volatility = volatility;
    }

    public String getName() { return name; }
    public double getInitialValue() { return initialValue; }
    public double getAnnualReturnRate() { return annualReturnRate; }
    public double getVolatility() { return volatility; }

    // Compound growth formula: A = P(1 + r)^t
    public double projectValue(int years) {
        return initialValue * Math.pow(1 + annualReturnRate, years);
    }
}

class Portfolio {
    private ArrayList<Asset> assets;

    public Portfolio() {
        this.assets = new ArrayList<>();
    }

    public void addAsset(Asset asset) {
        assets.add(asset);
    }

    public double getTotalInitialValue() {
        double total = 0;
        for (Asset a : assets) {
            total += a.getInitialValue();
        }
        return total;
    }

    public double getProjectedPortfolioValue(int years) {
        double total = 0;
        for (Asset a : assets) {
            total += a.projectValue(years);
        }
        return total;
    }

    // Weighted average return
    public double getWeightedReturn() {
        double totalValue = getTotalInitialValue();
        if (totalValue == 0) return 0;
        double weightedSum = 0;
        for (Asset a : assets) {
            weightedSum += (a.getInitialValue() / totalValue) * a.getAnnualReturnRate();
        }
        return weightedSum;
    }

    public void printSummary(int years) {
        System.out.println("\n--- PORTFOLIO PROJECTION (" + years + " YEARS) ---");
        for (Asset a : assets) {
            System.out.printf("%-20s | Initial: $%,10.2f | Projected: $%,10.2f%n",
                    a.getName(), a.getInitialValue(), a.projectValue(years));
        }
        System.out.println("---------------------------------------------------------");
        System.out.printf("Total Initial Value:   $%,10.2f%n", getTotalInitialValue());
        System.out.printf("Total Projected Value: $%,10.2f%n", getProjectedPortfolioValue(years));
        System.out.printf("Weighted Annual Return: %.2f%%%n", getWeightedReturn() * 100);
    }
}

public class FinancialSimulator {
    // Standard monthly loan amortization payment formula
    public static void printAmortizationSchedule(double principal, double annualRate, int years) {
        double monthlyRate = annualRate / 12.0;
        int totalPayments = years * 12;
        double monthlyPayment = (principal * monthlyRate) / (1 - Math.pow(1 + monthlyRate, -totalPayments));

        System.out.printf("\n--- LOAN AMORTIZATION SCHEDULE ($%,.2f at %.2f%% for %d yrs) ---%n",
                principal, annualRate * 100, years);
        System.out.printf("Monthly Payment: $%.2f%n", monthlyPayment);

        double balance = principal;
        for (int month = 1; month <= Math.min(totalPayments, 12); month++) { // Prints Year 1
            double interestPaid = balance * monthlyRate;
            double principalPaid = monthlyPayment - interestPaid;
            balance -= principalPaid;
            System.out.printf("Month %2d | Payment: $%7.2f | Principal: $%7.2f | Interest: $%6.2f | Balance: $%,9.2f%n",
                    month, monthlyPayment, principalPaid, interestPaid, Math.max(0, balance));
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Portfolio myPortfolio = new Portfolio();

        // Sample assets (you can replace this with interactive user input or CSV file reading)
        myPortfolio.addAsset(new Asset("S&P 500 Index ETF", 10000, 0.085, 0.16));
        myPortfolio.addAsset(new Asset("US Treasury Bonds", 5000, 0.042, 0.05));
        myPortfolio.addAsset(new Asset("Tech Growth Fund", 3000, 0.110, 0.24));

        System.out.print("Enter number of years to project portfolio growth: ");
        int years = scanner.nextInt();
        myPortfolio.printSummary(years);

        // Example loan amortization check
        printAmortizationSchedule(25000, 0.055, 5);
        scanner.close();
    }
}