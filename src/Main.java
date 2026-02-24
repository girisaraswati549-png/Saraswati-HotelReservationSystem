
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

// ---------------- INTERFACES ----------------
interface BookingOperations {
    void makeReservation(Reservation reservation);
    void cancelReservation(int reservationId);
}

interface Payment {
    void makePayment(double amount, String method) throws PaymentException;
}

// ---------------- CUSTOM EXCEPTION ----------------
class PaymentException extends Exception {
    public PaymentException(String message) {
        super(message);
    }
}

// ---------------- ABSTRACT CLASS ----------------
abstract class Person {
    protected int id;
    protected String name;
    protected String phone;

    public Person(int id, String name, String phone) {
        this.id = id;
        this.name = name;
        this.phone = phone;
    }

    public String getName() {
        return name;
    }
}

// ---------------- CUSTOMER ----------------
class Customer extends Person implements Payment {

    public Customer(int id, String name, String phone) {
        super(id, name, phone);
    }

    public void viewRooms(ArrayList<Room> rooms) {
        System.out.println("\n----- AVAILABLE ROOMS -----");
        for (Room r : rooms) {
            System.out.println(r.getRoomNumber() + ". " + r.getType()
                    + " - Rs " + r.getPrice() + " | Available: " + r.isAvailable());
        }
    }

    @Override
    public void makePayment(double amount, String method) throws PaymentException {
        if (amount <= 0) {
            throw new PaymentException("Invalid payment amount!");
        }
        System.out.println("Payment successful: Rs " + amount + " via " + method);
    }
}

// ---------------- ROOM ----------------
class Room {
    private int roomNumber;
    private String type;
    private double price;
    private boolean available = true;

    public Room(int roomNumber, String type, double price) {
        this.roomNumber = roomNumber;
        this.type = type;
        this.price = price;
    }

    public int getRoomNumber() { return roomNumber; }
    public String getType() { return type; }
    public double getPrice() { return price; }
    public boolean isAvailable() { return available; }

    public void book() { available = false; }
    public void cancel() { available = true; }
}

// ---------------- RESERVATION ----------------
class Reservation {
    private int reservationId;
    private Room room;

    public Reservation(int reservationId, Room room) {
        this.reservationId = reservationId;
        this.room = room;
    }

    public int getReservationId() { return reservationId; }

    public double getTotalAmount() {
        return room.getPrice();
    }

    public String toFileString() {
        return "Reservation ID: " + reservationId +
                " | Room: " + room.getRoomNumber() +
                " | Type: " + room.getType() +
                " | Amount: Rs " + room.getPrice();
    }
}

// ---------------- HOTEL ----------------
class Hotel implements BookingOperations {
    private ArrayList<Room> rooms = new ArrayList<>();
    private ArrayList<Reservation> reservations = new ArrayList<>();

    public void addRoom(Room room) {
        rooms.add(room);
    }

    public ArrayList<Room> getRooms() {
        return rooms;
    }

    @Override
    public void makeReservation(Reservation reservation) {
        reservations.add(reservation);
        System.out.println("Reservation successful.");
    }

    @Override
    public void cancelReservation(int reservationId) {
        reservations.removeIf(r -> r.getReservationId() == reservationId);
        System.out.println("Reservation cancelled.");
    }
}

// ---------------- FILE HANDLING ----------------
class FileManager {
    public static void saveReservation(Reservation reservation) {
        try (FileWriter fw = new FileWriter("hotel_reservations.txt", true)) {
            fw.write(reservation.toFileString() + "\n");
            System.out.println("Reservation saved to file.");
        } catch (IOException e) {
            System.out.println("File error occurred.");
        }
    }
}

// ---------------- MULTITHREADING ----------------
class ReservationProcessor extends Thread {
    private Reservation reservation;

    public ReservationProcessor(Reservation reservation) {
        this.reservation = reservation;
    }

    @Override
    public void run() {
        System.out.println("Processing reservation...");
        try { Thread.sleep(2000); } catch (InterruptedException e) {}
        System.out.println("Reservation processed. Amount: Rs " +
                reservation.getTotalAmount());
    }
}

// ---------------- MAIN ----------------
public class Main {
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        Hotel hotel = new Hotel();

        // Add Rooms
        hotel.addRoom(new Room(101, "Deluxe", 3000));
        hotel.addRoom(new Room(102, "Standard", 2000));
        hotel.addRoom(new Room(103, "Suite", 5000));

        Customer customer = new Customer(1, "Saraswati", "98XXXXXXXX");
        customer.viewRooms(hotel.getRooms());

        System.out.print("\nEnter room number to book: ");
        int choice = sc.nextInt();

        Room selectedRoom = null;
        for (Room r : hotel.getRooms()) {
            if (r.getRoomNumber() == choice && r.isAvailable()) {
                selectedRoom = r;
                break;
            }
        }

        if (selectedRoom == null) {
            System.out.println("Room not available.");
            return;
        }

        selectedRoom.book();
        Reservation reservation = new Reservation(1, selectedRoom);
        hotel.makeReservation(reservation);

        System.out.print("Enter payment method (Cash/Online): ");
        String method = sc.next();

        try {
            customer.makePayment(reservation.getTotalAmount(), method);
        } catch (PaymentException e) {
            System.out.println(e.getMessage());
        }

        FileManager.saveReservation(reservation);

        ReservationProcessor processor = new ReservationProcessor(reservation);
        processor.start();
    }
}
