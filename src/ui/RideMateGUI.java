package ui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import model.Ride;
import model.Student;
import service.RideService;

public class RideMateGUI extends JFrame {
    private JTextField txtId = new JTextField();
    private JTextField txtStudentId = new JTextField();
    private JTextField txtName = new JTextField();
    private JTextField txtEmail = new JTextField();
    private JTextField txtTime = new JTextField();
    private JTextField txtSeats = new JTextField();
    private JTextField txtFare = new JTextField();

    private String[] places = {
        "DIU Campus", "Savar Bus Stand", "Ashulia", "Mirpur",
        "Dhanmondi", "Uttara", "Gabtoli", "Other"
    };

    private JComboBox<String> cmbPickup = new JComboBox<String>(places);
    private JComboBox<String> cmbDestination = new JComboBox<String>(places);

    private JComboBox<String> cmbStatus =
        new JComboBox<String>(new String[] {
            "Open", "Full", "Completed"
        });

    private DefaultTableModel tableModel;
    private JTable rideTable;
    private RideService rideService = new RideService();

    public RideMateGUI() {
        setTitle("DIU RideMate - Campus Carpool Manager");
        setSize(1100, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JLabel heading = new JLabel("DIU RIDEMATE", SwingConstants.CENTER);
        heading.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 25));

        JPanel form = new JPanel(new GridLayout(9, 2, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Ride Information"));

        addField(form, "Ride ID (for search/update/delete/join):", txtId);
        addField(form, "Host Student ID:", txtStudentId);
        addField(form, "Host Name:", txtName);
        addField(form, "Host Email:", txtEmail);
        form.add(new JLabel("Pickup Point:"));
        form.add(cmbPickup);
        form.add(new JLabel("Destination:"));
        form.add(cmbDestination);
        addField(form, "Departure Time (e.g. 04:30 PM):", txtTime);
        addField(form, "Total Seats (1-8):", txtSeats);
        addField(form, "Fare per Seat (BDT):", txtFare);

        cmbDestination.setSelectedIndex(3);

        String[] columns = {
            "Ride ID", "Host", "Pickup", "Destination",
            "Time", "Seats Left", "Fare", "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        rideTable = new JTable(tableModel);
        rideTable.setAutoCreateRowSorter(true);
        JScrollPane tableScroll = new JScrollPane(rideTable);
        tableScroll.setBorder(BorderFactory.createTitledBorder("Available Rides"));

        JPanel statusPanel = new JPanel();
        statusPanel.add(new JLabel("Status:"));
        statusPanel.add(cmbStatus);

        JButton btnAdd = new JButton("Offer Ride");
        JButton btnSearch = new JButton("Search");
        JButton btnUpdate = new JButton("Update");
        JButton btnJoin = new JButton("Join Ride");
        JButton btnUpdateStatus = new JButton("Update Status");
        JButton btnDelete = new JButton("Delete");
        JButton btnClear = new JButton("Clear");

        JPanel buttons = new JPanel();
        buttons.add(btnAdd);
        buttons.add(btnSearch);
        buttons.add(btnUpdate);
        buttons.add(btnJoin);
        buttons.add(btnUpdateStatus);
        buttons.add(btnDelete);
        buttons.add(btnClear);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(statusPanel, BorderLayout.NORTH);
        bottom.add(buttons, BorderLayout.SOUTH);

        JPanel center = new JPanel(new GridLayout(1, 2, 10, 10));
        center.add(form);
        center.add(tableScroll);

        setLayout(new BorderLayout(10, 10));
        add(heading, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        btnAdd.addActionListener(e -> addRide());
        btnSearch.addActionListener(e -> searchRide());
        btnUpdate.addActionListener(e -> updateRide());
        btnJoin.addActionListener(e -> joinRide());
        btnUpdateStatus.addActionListener(e -> updateStatus());
        btnDelete.addActionListener(e -> deleteRide());
        btnClear.addActionListener(e -> clearFields());

        rideTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && rideTable.getSelectedRow() >= 0) {
                loadSelectedRide();
            }
        });

        setVisible(true);
    }

    private void addField(JPanel panel, String label, JTextField field) {
        panel.add(new JLabel(label));
        panel.add(field);
    }

    private void addRide() {
        if (!validateFields(false)) return;

        String id = rideService.createRideId();
        Student host = new Student(
            txtStudentId.getText().trim(),
            txtName.getText().trim(),
            txtEmail.getText().trim()
        );

        int seats = Integer.parseInt(txtSeats.getText().trim());

        Ride ride = new Ride(
            id, host,
            cmbPickup.getSelectedItem().toString(),
            cmbDestination.getSelectedItem().toString(),
            txtTime.getText().trim(),
            seats, seats,
            Integer.parseInt(txtFare.getText().trim()),
            "Open"
        );

        rideService.addRide(ride);
        refreshTable();
        txtId.setText(id);
        JOptionPane.showMessageDialog(this, "Ride offered. Your Ride ID is " + id);
    }

    private void searchRide() {
        String id = txtId.getText().trim();
        if (id.isEmpty()) {
            showMessage("Enter a Ride ID to search.");
            return;
        }

        Ride ride = rideService.searchRide(id);
        if (ride == null) {
            showMessage("Ride not found.");
            return;
        }

        showRide(ride);
        showMessage("Ride found.");
    }

    private void updateRide() {
        if (txtId.getText().trim().isEmpty()) {
            showMessage("Enter or select a Ride ID first.");
            return;
        }
        if (!validateFields(true)) return;

        boolean updated = rideService.updateRide(
            txtId.getText().trim(),
            cmbPickup.getSelectedItem().toString(),
            cmbDestination.getSelectedItem().toString(),
            txtTime.getText().trim(),
            Integer.parseInt(txtSeats.getText().trim()),
            Integer.parseInt(txtFare.getText().trim())
        );

        if (updated) {
            refreshTable();
            showMessage("Ride updated successfully.");
        } else {
            showMessage("Ride not found or seats are less than already booked.");
        }
    }

    private void joinRide() {
        String id = txtId.getText().trim();
        if (id.isEmpty()) {
            showMessage("Enter or select a Ride ID first.");
            return;
        }

        int result = rideService.joinRide(id);
        if (result == 0) {
            refreshTable();
            showMessage("Seat booked successfully!");
        } else if (result == 1) {
            showMessage("Ride not found.");
        } else {
            showMessage("This ride is not open or has no seat left.");
        }
    }

    private void updateStatus() {
        String id = txtId.getText().trim();
        if (id.isEmpty()) {
            showMessage("Please select a ride from the table.");
            return;
        }

        boolean changed = rideService.updateStatus(
            id, cmbStatus.getSelectedItem().toString()
        );

        if (changed) {
            refreshTable();
            showMessage("Status updated successfully!");
        } else {
            showMessage("Ride not found or no seat left to set Open.");
        }
    }

    private void deleteRide() {
        String id = txtId.getText().trim();
        if (id.isEmpty()) {
            showMessage("Enter or select a Ride ID first.");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
            this, "Delete ride " + id + "?", "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {
            if (rideService.deleteRide(id)) {
                refreshTable();
                clearFields();
                showMessage("Ride deleted.");
            } else {
                showMessage("Ride not found.");
            }
        }
    }

    private boolean validateFields(boolean updating) {
        if (txtStudentId.getText().trim().isEmpty()
                || txtName.getText().trim().isEmpty()
                || txtEmail.getText().trim().isEmpty()
                || txtTime.getText().trim().isEmpty()
                || txtSeats.getText().trim().isEmpty()
                || txtFare.getText().trim().isEmpty()) {
            showMessage("Please fill in all information fields.");
            return false;
        }
        if (updating && txtId.getText().trim().isEmpty()) {
            showMessage("Ride ID is required.");
            return false;
        }
        if (!txtEmail.getText().trim().contains("@")) {
            showMessage("Enter a valid email address.");
            return false;
        }
        if (cmbPickup.getSelectedItem().equals(cmbDestination.getSelectedItem())) {
            showMessage("Pickup and destination cannot be the same.");
            return false;
        }
        try {
            int seats = Integer.parseInt(txtSeats.getText().trim());
            int fare = Integer.parseInt(txtFare.getText().trim());
            if (seats < 1 || seats > 8 || fare < 0) {
                showMessage("Seats must be 1-8 and fare cannot be negative.");
                return false;
            }
        } catch (NumberFormatException ex) {
            showMessage("Seats and fare must be numbers.");
            return false;
        }
        return true;
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Ride ride : rideService.getAllRides()) {
            Object[] row = {
                ride.getRideId(),
                ride.getHost().getName(),
                ride.getPickup(),
                ride.getDestination(),
                ride.getDepartureTime(),
                ride.getAvailableSeats() + "/" + ride.getTotalSeats(),
                ride.getFare(),
                ride.getStatus()
            };
            tableModel.addRow(row);
        }
    }

    private void loadSelectedRide() {
        int row = rideTable.convertRowIndexToModel(rideTable.getSelectedRow());
        String id = tableModel.getValueAt(row, 0).toString();
        Ride ride = rideService.searchRide(id);
        if (ride != null) showRide(ride);
    }

    private void showRide(Ride ride) {
        txtId.setText(ride.getRideId());
        txtStudentId.setText(ride.getHost().getStudentId());
        txtName.setText(ride.getHost().getName());
        txtEmail.setText(ride.getHost().getEmail());
        cmbPickup.setSelectedItem(ride.getPickup());
        cmbDestination.setSelectedItem(ride.getDestination());
        txtTime.setText(ride.getDepartureTime());
        txtSeats.setText(String.valueOf(ride.getTotalSeats()));
        txtFare.setText(String.valueOf(ride.getFare()));
        cmbStatus.setSelectedItem(ride.getStatus());
    }

    private void clearFields() {
        txtId.setText("");
        txtStudentId.setText("");
        txtName.setText("");
        txtEmail.setText("");
        txtTime.setText("");
        txtSeats.setText("");
        txtFare.setText("");
        cmbPickup.setSelectedIndex(0);
        cmbDestination.setSelectedIndex(3);
        cmbStatus.setSelectedIndex(0);
        rideTable.clearSelection();
    }

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }
}