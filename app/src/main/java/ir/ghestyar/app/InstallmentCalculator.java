package ir.ghestyar.app;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class InstallmentCalculator {
    private InstallmentCalculator() {}

    public static Result calculate(BigDecimal cashPrice, BigDecimal advance,
                                   BigDecimal monthlyPercent, int months) {
        if (cashPrice == null || advance == null || monthlyPercent == null
                || cashPrice.signum() < 0 || advance.signum() < 0
                || advance.compareTo(cashPrice) > 0 || monthlyPercent.signum() < 0
                || months < 1 || months > 14) {
            throw new IllegalArgumentException("Invalid payment values");
        }
        BigDecimal balance = cashPrice.subtract(advance);
        BigDecimal monthlyProfit = balance.multiply(monthlyPercent).movePointLeft(2);
        BigDecimal totalProfit = monthlyProfit.multiply(BigDecimal.valueOf(months));
        BigDecimal installmentSum = balance.add(totalProfit);
        BigDecimal installment = installmentSum.divide(BigDecimal.valueOf(months), 0, RoundingMode.HALF_UP);
        BigDecimal overall = advance.add(installmentSum);
        return new Result(balance, monthlyProfit, totalProfit, installmentSum, installment, overall);
    }

    public static final class Result {
        public final BigDecimal balance, monthlyProfit, totalProfit, installmentSum, installment, overall;
        private Result(BigDecimal balance, BigDecimal monthlyProfit, BigDecimal totalProfit,
                       BigDecimal installmentSum, BigDecimal installment, BigDecimal overall) {
            this.balance = balance;
            this.monthlyProfit = monthlyProfit;
            this.totalProfit = totalProfit;
            this.installmentSum = installmentSum;
            this.installment = installment;
            this.overall = overall;
        }
    }
}
