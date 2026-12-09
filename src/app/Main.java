package app;
import model.SimShopModel;
import presenter.SimShopPresenter;
import view.SwingSimShopView;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SwingSimShopView view = new SwingSimShopView();
            SimShopModel model = new SimShopModel();
            SimShopPresenter presenter = new SimShopPresenter(model, view);

            view.setListener(presenter);
            view.setVisible(true);
            presenter.start();
        });
    }
}