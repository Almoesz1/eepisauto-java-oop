package eepisauto;

import static org.junit.jupiter.api.Assertions.*;

import eepisauto.exception.InvalidTransactionException;
import eepisauto.model.finance.ServicePackage;
import eepisauto.model.finance.Transaction;
import eepisauto.model.finance.TransactionType;
import eepisauto.model.user.Customer;
import eepisauto.model.user.DealerAdmin;
import eepisauto.model.vehicle.ElectricCar;
import eepisauto.model.vehicle.Vehicle;
import eepisauto.model.vehicle.VehicleCategory;
import eepisauto.service.CustomerFactory;
import eepisauto.service.DealershipEventListener;
import eepisauto.service.DealershipService;
import eepisauto.service.InMemoryRepository;
import eepisauto.service.Repository;
import eepisauto.service.VehicleDatasetLoader;
import eepisauto.service.VehicleFactory;
import eepisauto.service.VehicleSortStrategy;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * Suite uji otomatis JUnit 5 yang memverifikasi Dependency Inversion ({@link Repository}),
 * Strategy Pattern ({@link VehicleSortStrategy}), Simple Factory ({@link VehicleFactory}),
 * {@link VehicleDatasetLoader}, dan Observer Pattern ({@link DealershipEventListener} &amp; {@link eepisauto.service.AuditLogService}).
 *
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.1
 */
class ServiceAndPatternsTest {

    @Test
    void queryCatalogAndAllSortStrategiesWork() {
        DealershipService service = new DealershipService();

        List<Vehicle> hybrids = service.queryCatalog("", VehicleCategory.HYBRID, null, null, VehicleSortStrategy.DEFAULT);
        assertFalse(hybrids.isEmpty());
        assertTrue(hybrids.stream().allMatch(v -> v.getCategory() == VehicleCategory.HYBRID));

        List<Vehicle> byPriceAsc = service.queryCatalog("", null, null, null, VehicleSortStrategy.PRICE_ASC);
        for (int i = 1; i < byPriceAsc.size(); i++) {
            assertTrue(byPriceAsc.get(i - 1).getPrice() <= byPriceAsc.get(i).getPrice());
        }

        List<Vehicle> byPriceDesc = service.queryCatalog("", null, null, null, VehicleSortStrategy.PRICE_DESC);
        for (int i = 1; i < byPriceDesc.size(); i++) {
            assertTrue(byPriceDesc.get(i - 1).getPrice() >= byPriceDesc.get(i).getPrice());
        }

        List<Vehicle> byBrand = service.queryCatalog("", null, null, null, VehicleSortStrategy.BRAND_ASC);
        for (int i = 1; i < byBrand.size(); i++) {
            assertTrue(byBrand.get(i - 1).getBrand().compareToIgnoreCase(byBrand.get(i).getBrand()) <= 0);
        }

        List<Vehicle> byStockDesc = service.queryCatalog("", null, null, null, VehicleSortStrategy.STOCK_DESC);
        for (int i = 1; i < byStockDesc.size(); i++) {
            assertTrue(byStockDesc.get(i - 1).getStock() >= byStockDesc.get(i).getStock());
        }

        List<Vehicle> porscheUnder2B = service.queryCatalog("porsche", null, 2_000_000_000.0, null, VehicleSortStrategy.DEFAULT);
        assertTrue(porscheUnder2B.stream().allMatch(v -> v.getBrand().equalsIgnoreCase("Porsche") && v.getPrice() < 2_000_000_000.0));
    }

    @Test
    void dependencyInversionAcceptsCustomRepositoryImplementation() throws Exception {
        Repository<Vehicle> customRepo = new InMemoryRepository<>();
        Vehicle customEv = new ElectricCar("Polestar", "2 Dual Motor", 1_100_000_000.0, 3, "Snow", 82, 590);
        customRepo.add(customEv);

        DealershipService service = new DealershipService(customRepo);
        assertEquals(1, service.getCatalogCount());
        assertEquals(3, service.getTotalPhysicalStock());
        assertEquals("Polestar 2 Dual Motor", service.queryCatalog("polestar", null, null, null, null).get(0).getFullName());

        DealerAdmin admin = CustomerFactory.createAdmin("ADM-DIP", "Admin DIP", "IT");
        Vehicle added = VehicleFactory.createGas("Mazda", "MX-5", 890_000_000.0, 2, "Red", 2000, "6-Speed MT");
        service.addNewVehicle(admin, added);
        assertEquals(2, customRepo.count());
    }

    @Test
    void observerPatternRecordsTransactionsCashbackAndNetRevenue() throws Exception {
        DealershipService service = new DealershipService();
        List<Transaction> observed = new ArrayList<>();
        DealershipEventListener listener = observed::add;
        service.addEventListener(listener);

        Customer gold = CustomerFactory.createCustomer("CUST-001", "Mustofa", 8_000_000_000.0);
        Vehicle target = service.getCatalog().get(0);

        Transaction purchase = service.purchaseVehicle(gold, target, "EEPIS10");
        Transaction reward = service.claimDailyReward(gold);

        // Purchase + Gold Cashback + Daily Reward = 3 recorded events
        assertEquals(3, observed.size());
        assertEquals(3, service.getAuditLogService().getTotalRecordedCount());
        assertTrue(observed.stream().anyMatch(t -> t.getType() == TransactionType.CASHBACK));

        double expectedCashback = purchase.getAmount() * 0.02;
        double expectedPayouts = expectedCashback + reward.getAmount();
        assertEquals(purchase.getAmount(), service.getAuditLogService().getTotalDealershipRevenue(), 0.01);
        assertEquals(expectedPayouts, service.getAuditLogService().getTotalDealershipPayouts(), 0.01);
        assertEquals(purchase.getAmount() - expectedPayouts, service.getAuditLogService().getNetDealershipRevenue(), 0.01);
        assertEquals(reward.getInvoiceId(), service.getAuditLogService().getHistoryNewestFirst().get(0).getInvoiceId());

        service.removeEventListener(listener);
        service.serviceVehicle(gold, target, ServicePackage.STANDARD);
        assertEquals(3, observed.size());
        assertEquals(4, service.getAuditLogService().getTotalRecordedCount());
    }

    @Test
    void dealerAdminCanAddNewVehicleAndDuplicateIsRejected() throws Exception {
        DealershipService service = new DealershipService();
        int initialCount = service.getCatalogCount();
        DealerAdmin admin = CustomerFactory.createAdmin("ADM-02", "Supervisor", "Fleet");

        Vehicle lexus = VehicleFactory.createByCategory(
                VehicleCategory.HYBRID, "Lexus", "RX 500h", 1_950_000_000.0, 3, "Titanium", 24, 85, "6-Speed AT");
        service.addNewVehicle(admin, lexus);

        assertEquals(initialCount + 1, service.getCatalogCount());
        assertEquals(1, service.getAuditLogService().getTotalRecordedCount());

        Vehicle duplicate = VehicleFactory.createByCategory(
                VehicleCategory.HYBRID, "Lexus", "RX 500h", 1_950_000_000.0, 2, "Titanium", 24, 85, "6-Speed AT");
        assertThrows(InvalidTransactionException.class, () -> service.addNewVehicle(admin, duplicate));
    }

    @Test
    void serviceWorkflowCoversServiceTradeInRestockAndTestDriveCoins() throws Exception {
        DealershipService service = new DealershipService();
        Customer silver = CustomerFactory.createCustomer("CUST-002", "Reza", 2_500_000_000.0);
        DealerAdmin admin = CustomerFactory.createAdmin("ADM-03", "Ops", "Showroom");
        Vehicle car = service.queryCatalog("Ioniq 5 N", VehicleCategory.ELECTRIC, null, null, null).get(0);

        Transaction bonus = service.awardTestDriveCoins(silver, car, 7);
        assertEquals(700_000.0, bonus.getAmount(), 0.01);
        assertThrows(InvalidTransactionException.class, () -> service.awardTestDriveCoins(silver, car, 0));

        service.purchaseVehicle(silver, car);
        Transaction srv = service.serviceVehicle(silver, car, ServicePackage.PREMIUM);
        assertTrue(srv.getAmount() > 0);

        Transaction tradeIn = service.tradeInVehicle(silver, 0);
        assertTrue(tradeIn.getAmount() > 0);
        assertTrue(silver.isGarageEmpty());

        int stockBefore = car.getStock();
        service.restockVehicle(admin, car, 3);
        assertEquals(stockBefore + 3, car.getStock());
    }

    @Test
    void datasetLoaderParsesAllSixCategoriesAndExact82PhysicalStock() throws Exception {
        List<Vehicle> loaded = VehicleDatasetLoader.loadDefaultDataset();
        assertEquals(30, loaded.size());

        int totalStock = loaded.stream().mapToInt(Vehicle::getStock).sum();
        assertEquals(82, totalStock);

        Set<VehicleCategory> categories = EnumSet.noneOf(VehicleCategory.class);
        for (Vehicle v : loaded) {
            categories.add(v.getCategory());
        }
        assertEquals(EnumSet.allOf(VehicleCategory.class), categories);
    }

    @Test
    void datasetLoaderRejectsMissingCsvResource() {
        assertThrows(InvalidTransactionException.class,
                () -> VehicleDatasetLoader.loadFromResource("/data/does_not_exist.csv"));
    }

    @Test
    void inMemoryRepositorySupportsRemoveAndFindBy() {
        Repository<Vehicle> repo = new InMemoryRepository<>();
        Vehicle a = VehicleFactory.createElectric("BYD", "Atto 3", 515_000_000.0, 3, "White", 60, 480);
        Vehicle b = VehicleFactory.createGas("Honda", "Civic", 620_000_000.0, 2, "Red", 1500, "CVT");
        repo.add(a);
        repo.add(b);

        assertEquals(2, repo.count());
        assertEquals(1, repo.findBy(v -> v.getCategory() == VehicleCategory.ELECTRIC).size());
        assertTrue(repo.remove(a));
        assertEquals(1, repo.count());
        assertFalse(repo.remove(a));
    }

    @Test
    void gameEntitiesAdvanceAndDetectHitboxIntersection() {
        eepisauto.game.CoinPickup coin = new eepisauto.game.CoinPickup(1, 100.0);
        eepisauto.game.TrafficCar traffic = new eepisauto.game.TrafficCar(1, 100.0, javafx.scene.paint.Color.RED);

        coin.advance(25.0);
        traffic.advance(25.0);
        assertEquals(125.0, coin.getY(), 0.001);
        assertEquals(125.0, traffic.getY(), 0.001);
        assertTrue(coin.intersects(200.0, 190.0, 120.0, 40.0, 60.0));
        assertFalse(coin.intersects(200.0, 50.0, 120.0, 40.0, 60.0));
        assertTrue(traffic.intersects(200.0, 190.0, 120.0, 40.0, 60.0));
    }
}
