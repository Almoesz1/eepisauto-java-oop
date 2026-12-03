package eepisauto;

import static org.junit.jupiter.api.Assertions.*;

import eepisauto.model.finance.Transaction;
import eepisauto.model.user.Customer;
import eepisauto.model.user.DealerAdmin;
import eepisauto.model.vehicle.Vehicle;
import eepisauto.model.vehicle.VehicleCategory;
import eepisauto.service.CustomerFactory;
import eepisauto.service.DealershipService;
import eepisauto.service.VehicleDatasetLoader;
import eepisauto.service.VehicleFactory;
import eepisauto.service.VehicleSortStrategy;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * Unit test yang memverifikasi Generic Repository ({@code VehicleInventory}),
 * Strategy Pattern ({@code VehicleSortStrategy}), Factory Pattern ({@code VehicleFactory}),
 * dan Observer Pattern ({@code DealershipEventListener} &amp; {@code AuditLogService}).
 */
class ServiceAndPatternsTest {

    @Test
    void genericInventoryQueryAndStrategySortingWork() {
        DealershipService service = new DealershipService();

        List<Vehicle> hybrids = service.getInventory().query("", VehicleCategory.HYBRID, null, null, VehicleSortStrategy.DEFAULT);
        assertFalse(hybrids.isEmpty());
        assertTrue(hybrids.stream().allMatch(v -> v.getCategory() == VehicleCategory.HYBRID));

        List<Vehicle> byPriceAsc = service.getInventory().query("", null, null, null, VehicleSortStrategy.PRICE_ASC);
        for (int i = 1; i < byPriceAsc.size(); i++) {
            assertTrue(byPriceAsc.get(i - 1).getPrice() <= byPriceAsc.get(i).getPrice());
        }

        List<Vehicle> byPriceDesc = service.getInventory().query("", null, null, null, VehicleSortStrategy.PRICE_DESC);
        for (int i = 1; i < byPriceDesc.size(); i++) {
            assertTrue(byPriceDesc.get(i - 1).getPrice() >= byPriceDesc.get(i).getPrice());
        }
    }

    @Test
    void observerPatternRecordsTransactionsAndUpdatesRevenue() throws Exception {
        DealershipService service = new DealershipService();
        List<Transaction> observed = new ArrayList<>();
        service.addEventListener(observed::add);

        Customer gold = CustomerFactory.createCustomer("3125600065", "Mustofa", 8_000_000_000.0);
        Vehicle target = service.getInventory().findAll().get(0);

        Transaction purchase = service.purchaseVehicle(gold, target, "EEPIS10");
        Transaction reward = service.claimDailyReward(gold);

        assertEquals(2, observed.size());
        assertEquals(2, service.getAuditLogService().getTotalRecordedCount());
        assertEquals(purchase.getAmount(), service.getAuditLogService().getTotalDealershipRevenue(), 0.01);
        assertEquals(reward.getInvoiceId(), service.getAuditLogService().getHistoryNewestFirst().get(0).getInvoiceId());
    }

    @Test
    void dealerAdminCanAddNewVehicleViaFactory() throws Exception {
        DealershipService service = new DealershipService();
        int initialCount = service.getInventory().count();
        DealerAdmin admin = CustomerFactory.createAdmin("ADM-02", "Supervisor", "Fleet");

        Vehicle lexus = VehicleFactory.createByCategory(
                VehicleCategory.HYBRID, "Lexus", "RX 500h", 1_950_000_000.0, 3, "Titanium", 2400, 18, "6-Speed AT");
        service.addNewVehicle(admin, lexus);

        assertEquals(initialCount + 1, service.getInventory().count());
        assertEquals(1, service.getAuditLogService().getTotalRecordedCount());
    }

    @Test
    void datasetLoaderParsesAllSixVehicleCategoriesFromCsv() throws Exception {
        List<Vehicle> loaded = VehicleDatasetLoader.loadDefaultDataset();
        assertEquals(30, loaded.size());

        Set<VehicleCategory> categories = EnumSet.noneOf(VehicleCategory.class);
        for (Vehicle v : loaded) {
            categories.add(v.getCategory());
        }
        assertEquals(EnumSet.allOf(VehicleCategory.class), categories);
    }
}
