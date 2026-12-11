package ir.ghestyar.app;

import org.junit.Test;
import java.math.BigDecimal;
import static org.junit.Assert.assertEquals;

public class InstallmentCalculatorTest {
    @Test public void exampleSixMonths() {
        InstallmentCalculator.Result r = InstallmentCalculator.calculate(
            new BigDecimal("100000000"), new BigDecimal("40000000"),
            new BigDecimal("5"), 6);
        assertEquals(0, r.balance.compareTo(new BigDecimal("60000000")));
        assertEquals(0, r.monthlyProfit.compareTo(new BigDecimal("3000000")));
        assertEquals(0, r.totalProfit.compareTo(new BigDecimal("18000000")));
        assertEquals(0, r.installment.compareTo(new BigDecimal("13000000")));
        assertEquals(0, r.overall.compareTo(new BigDecimal("118000000")));
    }
    @Test public void halfPercent() {
        InstallmentCalculator.Result r = InstallmentCalculator.calculate(
            new BigDecimal("10000000"), BigDecimal.ZERO, new BigDecimal("4.5"), 4);
        assertEquals(0, r.monthlyProfit.compareTo(new BigDecimal("450000")));
        assertEquals(0, r.overall.compareTo(new BigDecimal("11800000")));
    }
    @Test(expected = IllegalArgumentException.class) public void invalidDownPayment() {
        InstallmentCalculator.calculate(new BigDecimal("100"), new BigDecimal("101"), new BigDecimal("5"), 6);
    }
}
