package ir.ac.kntu;

import ir.ac.kntu.model.users.staff.Manager;
import ir.ac.kntu.repository.*;
import ir.ac.kntu.ui.MainApp;


public class Main {

    public static void main(String[] args) {
        MainApp.main(args);
    }

    public static void saveDataInBackground() {
        Thread savingThread = new Thread(
                Main::saveData, "library-data-saver"
        );
        savingThread.start();
    }

    public static void loadData() {
        FileRepository.loadDay();
        SettingsRepository.load();
        FileRepository.loadSellers();
        FileRepository.loadSupporters();
        FileRepository.loadRegularUsers();
        FileRepository.loadItems();
        NotificationFileRepository.load();
        FileRepository.loadReservations();
        FileRepository.loadMessages();
        FileRepository.loadManagers();
        ensureRootManager();
    }

    private static void ensureRootManager() {
        for (Manager manager : UserRepository.getInstance().getManagers()) {
            if (manager.getId().equals("MGR-1001")) {
                return;
            }
        }
        Manager root = new Manager(
                "MGR-1001", "HESHMAT", "HASHEMI",
                "P@rsa1385!", null, true
        );
        UserRepository.getInstance().addManager(root);
    }

    private static void saveData() {
        FileRepository.saveDay();
        SettingsRepository.save();
        FileRepository.saveRegularUsers(
                UserRepository.getInstance().getRegularUsers()
        );
        FileRepository.saveSupporters(
                UserRepository.getInstance().getSupporters()
        );
        FileRepository.saveItems(
                ItemRepository.getInstance().getAllItems()
        );
        FileRepository.saveReservations(
                ReservationRepository.getInstance().getActiveReservations()
        );
        NotificationFileRepository.save(
                NotificationRepository.getInstance().getAllNotifications()
        );
        FileRepository.saveMessages(
                MessageRepository.getInstance().getAllMessages()
        );
        FileRepository.saveSellers(
                UserRepository.getInstance().getSellers()
        );
        FileRepository.saveManagers(
                UserRepository.getInstance().getManagers()
        );
    }

}

