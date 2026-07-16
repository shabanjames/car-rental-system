package com.zanzibar.carrental.config;

import com.zanzibar.carrental.model.Car;
import com.zanzibar.carrental.repository.CarRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final CarRepository carRepository;

    public DataSeeder(CarRepository carRepository) {
        this.carRepository = carRepository;
    }

    @Override
    public void run(String... args) {
        if (carRepository.count() == 0) {
            carRepository.saveAll(List.of(
                    car("Toyota Noah", "Toyota", "Family Cars / MPV", 100000.00, 8, "/images/image1.jpg", "Gari ya kiotomatiki, AC kali, milango ya kuteleza. Ni chaguo bora kwa ziara za familia kuelekea Nungwi."),
                    car("Toyota Voxy", "Toyota", "Family Cars / MPV", 110000.00, 8, "/images/image2.jpg", "Muundo wa kisasa wa kifahari ndani, mfumo wa Hybrid unaobana matumizi ya mafuta."),
                    car("Toyota Wish", "Toyota", "Family Cars / MPV", 80000.00, 7, "/images/image3.jpg", "Viti 7 vinavyoweza kukunjwa ili kuongeza nafasi ya mizigo. Gari nyepesi na ya bajeti ya kawaida."),
                    car("Honda Freed", "Honda", "Family Cars / MPV", 75000.00, 7, "/images/image4.jpg", "Gari ndogo ya familia, ni rahisi sana kuendesha na kupaki kwenye mitaa membamba ya Stone Town."),
                    car("Nissan Serena", "Nissan", "Family Cars / MPV", 95000.00, 8, "/images/image5.jpg", "Ina nafasi kubwa sana ya viti 8, paa la kioo, na mfumo wa Eco-Mode kwa matembezi ya familia."),
                    car("Toyota Land Cruiser 300", "Toyota", "Luxury Cars", 350000.00, 7, "/images/image6.jpg", "Gari ya kifahari ya mkuu wa kazi, viti vya ngozi, injini yenye nguvu kubwa ya V6 na mfumo imara wa 4x4."),
                    car("Range Rover Vogue", "Range Rover", "Luxury Cars", 450000.00, 5, "/images/image7.jpg", "Ufahari wa kiwango cha juu, paa la kioo linalofunguka, mfumo wa sauti wa kisasa. Inafaa kwa wageni maalum wa VIP."),
                    car("Mercedes-Benz S-Class", "Mercedes-Benz", "Luxury Cars", 500000.00, 5, "/images/image8.jpg", "Faraja ya daraja la kwanza, mfumo wa kisasa wa kuzuia mitikisiko. Inafaa kwa mikutano ya kiserikali."),
                    car("BMW 7 Series", "BMW", "Luxury Cars", 480000.00, 5, "/images/image9.jpg", "Toleo la kifahari la M-Sport, mfumo wa injini pacha ya Turbo, na kidhibiti cha hali ya hewa cha kidijitali."),
                    car("Lexus LX 600", "Lexus", "Luxury Cars", 400000.00, 7, "/images/image10.jpg", "Gari kubwa la kifahari la 4x4, mfumo wa kurekebisha urefu wa gari kiotomatiki. Ni nembo ya heshima."),
                    car("Toyota Coaster", "Toyota", "Minibus / Bus", 250000.00, 30, "/images/image11.jpg", "Basi la watalii la viti 30, AC huru kwa kila kiti, na mfumo wa maikrofoni kwa ajili ya waongoza watalii."),
                    car("Mitsubishi Rosa", "Mitsubishi", "Minibus / Bus", 260000.00, 33, "/images/image12.jpg", "Basi kubwa la viti 33, chasi imara inayostahimili safari ndefu. Inafaa kwa vikundi vya shule au timu."),
                    car("Nissan Civilian", "Nissan", "Minibus / Bus", 240000.00, 30, "/images/image13.jpg", "Viti 30 vyenye nafasi kubwa ya kunyoosha miguu. Inafaa kwa mapokezi ya vikundi kutoka Uwanja wa Ndege."),
                    car("Hyundai County", "Hyundai", "Minibus / Bus", 230000.00, 28, "/images/image14.jpg", "Viti 28 vya kitambaa vya kifahari, mwendo mwanana usio na mitikisiko. Inafaa kwa safari za kiofisi."),
                    car("Isuzu Journey", "Isuzu", "Minibus / Bus", 220000.00, 29, "/images/image15.jpg", "Basi la viti 29, gharama nafuu ya uendeshaji, chasi ngumu iliyotengenezwa kwa ajili ya barabara za vijijini.")
            ));
        }
    }

    private Car car(String name, String brand, String type, double pricePerDay, int seats, String imageUrl, String description) {
        Car car = new Car();
        car.setName(name);
        car.setBrand(brand);
        car.setType(type);
        car.setPricePerDay(pricePerDay);
        car.setSeats(seats);
        car.setImageUrl(imageUrl);
        car.setDescription(description);
        car.setAvailable(true);
        return car;
    }
}
