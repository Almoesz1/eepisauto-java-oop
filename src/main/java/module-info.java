module eepisauto {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;

    opens eepisauto to javafx.fxml;
    opens eepisauto.controller to javafx.fxml;

    exports eepisauto;
    exports eepisauto.contract;
    exports eepisauto.exception;
    exports eepisauto.model.finance;
    exports eepisauto.model.user;
    exports eepisauto.model.vehicle;
    exports eepisauto.service;
    exports eepisauto.game;
    exports eepisauto.controller;
}
