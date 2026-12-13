package app;

import model.SimShopModel;
import presenter.SimShopPresenter;
import view.SwingSimShopView;

import javax.swing.*;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Clock studyClock = Clock.fixed(Instant.parse("2026-12-03T12:00:00Z"), ZoneOffset.UTC);
            SimShopModel model = new SimShopModel(studyClock);
            SwingSimShopView view = new SwingSimShopView();
            SimShopPresenter presenter = new SimShopPresenter(model, view);
            view.setListener(presenter);
            view.setVisible(true);
            presenter.start();
        });
    }
}