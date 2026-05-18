module com.vibe {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.media;
    requires java.sql;
    requires com.zaxxer.hikari;
    requires org.slf4j;
    requires ch.qos.logback.classic;
    requires jbcrypt;
    requires java.desktop;

    opens com.vibe to javafx.fxml;
    opens com.vibe.controller to javafx.fxml;
    opens com.vibe.model to javafx.base;
    opens com.vibe.model.enums to javafx.base;

    exports com.vibe;
    exports com.vibe.config;
    exports com.vibe.controller;
    exports com.vibe.model;
    exports com.vibe.model.enums;
    exports com.vibe.dao;
    exports com.vibe.service;
    exports com.vibe.util;
}
