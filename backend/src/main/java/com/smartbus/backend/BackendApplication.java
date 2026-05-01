package com.smartbus.backend;

import com.smartbus.backend.entity.Bus;
import com.smartbus.backend.entity.Route;
import com.smartbus.backend.entity.RouteStop;
import com.smartbus.backend.entity.Stop;
import com.smartbus.backend.security.Role;
import com.smartbus.backend.repository.BusRepository;
import com.smartbus.backend.repository.RouteRepository;
import com.smartbus.backend.repository.RouteStopRepository;
import com.smartbus.backend.repository.StopRepository;
import com.smartbus.backend.repository.TripRepository;
import com.smartbus.backend.service.TripSchedulerService;
import com.smartbus.backend.service.UserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@SpringBootApplication
@EnableScheduling
public class BackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(BackendApplication.class, args);
    }

    @Bean
    CommandLineRunner seedUsers(UserService userService) {
        return args -> {
            userService.ensureUserCredentials("passenger1", "Pax@2026Bus!", Role.PASSENGER);
            userService.ensureUserCredentials("conductor1", "Cond@2026Bus!", Role.CONDUCTOR);
            userService.ensureUserCredentials("admin1", "Admin@2026Bus!", Role.ADMIN);
        };
    }

    @Bean
    CommandLineRunner seedTransitData(
            BusRepository busRepository,
            RouteRepository routeRepository,
            StopRepository stopRepository,
            RouteStopRepository routeStopRepository,
            TripRepository tripRepository,
            TripSchedulerService tripSchedulerService) {
        return args -> {
            // Check if we need to reseed completely due to data expansion
            if (stopRepository.count() < 80 || busRepository.count() < 120) {
                routeStopRepository.deleteAll();
                tripRepository.deleteAll();
                stopRepository.deleteAll();
                routeRepository.deleteAll();
                busRepository.deleteAll();
            }

            if (stopRepository.count() == 0) {
                createStops(stopRepository);
            }

            if (routeRepository.count() == 0) {
                createRoutes(routeRepository);
            }

            if (busRepository.count() == 0) {
                createBuses(busRepository);
            }

            createRouteStops(routeRepository, stopRepository, routeStopRepository);

            // Always regenerate trips to ensure fresh occupancy data
            tripRepository.deleteAll();
            tripSchedulerService.generateDailySchedule();
        };
    }

    private void createStops(StopRepository stopRepository) {
        Object[][] stopData = {
                { "Gandhipuram", 11.0168, 76.9558 },
                { "RS Puram", 11.0045, 76.9607 },
                { "Town Hall", 11.0150, 76.9685 },
                { "Peelamedu", 11.0248, 77.0213 },
                { "Singanallur", 11.0038, 77.0288 },
                { "Ukkadam", 10.9966, 76.9597 },
                { "Podanur Junction", 10.9897, 76.9680 },
                { "Sulur", 11.0296, 77.1178 },
                { "Pollachi Road", 10.9744, 76.9471 },
                { "Saibaba Colony", 11.0282, 76.9638 },
                { "Race Course", 11.0191, 76.9678 },
                { "Ramanathapuram", 11.0056, 76.9811 },
                { "Ganapathy", 11.0378, 76.9650 },
                { "Kovaipudur", 10.9787, 76.9408 },
                { "Kavundampalayam", 11.0501, 76.9775 },
                { "Vadavalli", 11.0189, 76.9097 },
                { "Thondamuthur", 11.0053, 76.8663 },
                { "Perur", 10.9781, 76.9206 },
                { "Kalapatti", 11.0594, 77.0246 },
                { "Kuniyamuthur", 10.9887, 76.9302 },
                { "Chinnavedampatti", 11.0722, 76.9892 },
                { "Ondipudur", 11.0114, 77.0458 },
                { "Vellalore", 10.9862, 77.0231 },
                { "Thudiyalur", 11.0684, 76.9665 },
                { "Madukkarai", 10.9432, 76.9617 },
                { "Saravanampatty", 11.0770, 77.0090 },
                { "Chettipalayam", 11.0412, 76.9210 },
                { "Pappampatti", 11.0920, 77.0350 },
                { "Keeranatham", 11.0436, 77.0571 },
                { "Avinashi Road", 11.0300, 77.0400 },
                { "Coimbatore Airport", 11.0296, 77.0436 },
                { "Coimbatore Junction", 11.0017, 76.9672 },
                { "Coimbatore North", 11.0217, 76.9782 },
                { "Mettupalayam Road", 11.0476, 76.9583 },
                { "Sai Baba Ashram", 11.0282, 76.9638 },
                { "Edayarpalayam", 11.0561, 77.0122 },
                { "Nehru Nagar", 11.0390, 76.9728 },
                { "Krishna Nagar", 11.0060, 76.9750 },
                { "Trichy Road", 11.0100, 77.0100 },
                { "DB Road", 11.0072, 76.9651 },
                { "Park Gate", 11.0236, 76.9625 },
                { "Lakshmi Mills", 11.0133, 76.9596 },
                { "Sivananda Colony", 11.0321, 76.9588 },
                { "Vasanth Nagar", 10.9998, 76.9698 },
                { "Hopes College", 11.0209, 76.9583 },
                { "Kongu Hospital", 11.0289, 76.9557 },
                { "Palamalai Road", 10.9878, 76.9500 },
                { "Ponnurunni", 11.0120, 76.9540 },
                { "SITRA", 11.0215, 77.0180 },
                { "Suguna Residency", 11.0351, 76.9712 },
                { "Sowripalayam", 11.0018, 77.0012 },
                { "Koundampalayam", 11.0485, 76.9756 },
                { "Pattanam", 11.0145, 76.9460 },
                { "Kanjikode", 10.9718, 76.9435 },
                { "Kinathukadavu", 10.9153, 76.9378 },
                { "Zamin Uthukuli", 10.9867, 76.9854 },
                { "Eachanari", 10.9748, 77.0321 },
                { "Selvapuram", 11.0026, 76.9545 },
                { "Sundarapuram", 10.9926, 76.9368 },
                { "Kurumbapalayam", 11.0423, 76.9397 },
                { "Thanneer Pandal", 11.0163, 76.9488 },
                { "Marudamalai", 11.0612, 76.9233 },
                { "Anaimalai Road", 10.9745, 77.0145 },
                { "Anna Nagar CBE", 11.0410, 76.9650 },
                { "Rathinapuri", 11.0091, 76.9878 },
                { "Kunnamkulam Colony", 11.0222, 76.9768 },
                { "Tatabad", 11.0167, 76.9596 },
                { "AvinashiRoad Signal", 11.0342, 77.0153 },
                { "Pirivu", 11.0051, 76.9622 },
                { "Bharathiyar University", 11.0869, 76.9780 },
                { "CIT Nagar", 11.0198, 76.9667 },
                { "Sugunapuram", 10.9823, 76.9521 },
                { "Pooluvapatti", 11.0700, 76.9500 },
                { "Avichi School", 11.0078, 76.9715 },
                { "Cheran Nagar", 11.0478, 77.0365 },
                { "Venkitapuram", 11.0060, 76.9580 },
                { "Goldwins", 11.0322, 77.0225 },
                { "Krishnasamy Nagar", 10.9955, 77.0045 },
                { "Nanjundapuram", 10.9959, 77.0150 },
                { "Siddhapudur", 11.0132, 76.9648 }
        };

        for (Object[] data : stopData) {
            stopRepository.save(newStop((String) data[0], (Double) data[1], (Double) data[2]));
        }
    }

    private void createRoutes(RouteRepository routeRepository) {
        String[][] routeDefs = {
                { "101: Gandhipuram to Singanallur", "Gandhipuram to Singanallur via Peelamedu" },
                { "101R: Singanallur to Gandhipuram", "Singanallur to Gandhipuram via Peelamedu" },
                { "102: Gandhipuram to RS Puram", "Gandhipuram to RS Puram via Town Hall" },
                { "102R: RS Puram to Gandhipuram", "RS Puram to Gandhipuram via Town Hall" },
                { "103: Gandhipuram to Ukkadam", "Gandhipuram to Ukkadam" },
                { "103R: Ukkadam to Gandhipuram", "Ukkadam to Gandhipuram" },
                { "104: Gandhipuram to Coimbatore Junction", "Gandhipuram to Coimbatore Junction" },
                { "104R: Coimbatore Junction to Gandhipuram", "Coimbatore Junction to Gandhipuram" },
                { "105: Saibaba Colony to Peelamedu", "Saibaba Colony to Peelamedu via Race Course" },
                { "105R: Peelamedu to Saibaba Colony", "Peelamedu to Saibaba Colony via Race Course" },
                { "106: Gandhipuram to Sulur", "Gandhipuram to Sulur via Peelamedu" },
                { "106R: Sulur to Gandhipuram", "Sulur to Gandhipuram via Peelamedu" },
                { "107: Ukkadam to Peelamedu", "Ukkadam to Peelamedu via Singanallur" },
                { "107R: Peelamedu to Ukkadam", "Peelamedu to Ukkadam via Singanallur" },
                { "108: RS Puram to Singanallur", "RS Puram to Singanallur via Ramanathapuram" },
                { "108R: Singanallur to RS Puram", "Singanallur to RS Puram via Ramanathapuram" },
                { "109: Podanur Junction to Gandhipuram", "Podanur Junction to Gandhipuram via Ukkadam" },
                { "109R: Gandhipuram to Podanur Junction", "Gandhipuram to Podanur Junction via Ukkadam" },
                { "110: Vadavalli to Gandhipuram", "Vadavalli to Gandhipuram via RS Puram" },
                { "110R: Gandhipuram to Vadavalli", "Gandhipuram to Vadavalli via RS Puram" },
                { "111: Ganapathy to Coimbatore Junction", "Ganapathy to Coimbatore Junction" },
                { "111R: Coimbatore Junction to Ganapathy", "Coimbatore Junction to Ganapathy" },
                { "112: Kovaipudur to Gandhipuram", "Kovaipudur to Gandhipuram via Perur" },
                { "112R: Gandhipuram to Kovaipudur", "Gandhipuram to Kovaipudur via Perur" },
                { "113: Kavundampalayam to Peelamedu", "Kavundampalayam to Peelamedu" },
                { "113R: Peelamedu to Kavundampalayam", "Peelamedu to Kavundampalayam" },
                { "114: Saravanampatty to Gandhipuram", "Saravanampatty to Gandhipuram via Kalapatti" },
                { "114R: Gandhipuram to Saravanampatty", "Gandhipuram to Saravanampatty via Kalapatti" },
                { "115: Madukkarai to Gandhipuram", "Madukkarai to Gandhipuram via Podanur" },
                { "115R: Gandhipuram to Madukkarai", "Gandhipuram to Madukkarai via Podanur" },
                { "116: Thudiyalur to RS Puram", "Thudiyalur to RS Puram via Ganapathy" },
                { "116R: RS Puram to Thudiyalur", "RS Puram to Thudiyalur via Ganapathy" },
                { "117: Chinnavedampatti to Singanallur", "Chinnavedampatti to Singanallur" },
                { "117R: Singanallur to Chinnavedampatti", "Singanallur to Chinnavedampatti" },
                { "118: Ondipudur to Gandhipuram", "Ondipudur to Gandhipuram via Ramanathapuram" },
                { "118R: Gandhipuram to Ondipudur", "Gandhipuram to Ondipudur via Ramanathapuram" },
                { "119: Coimbatore Airport to Gandhipuram", "Airport to Gandhipuram via Peelamedu" },
                { "119R: Gandhipuram to Coimbatore Airport", "Gandhipuram to Airport via Peelamedu" },
                { "120: Chettipalayam to Peelamedu", "Chettipalayam to Peelamedu via Gandhipuram" },
                { "120R: Peelamedu to Chettipalayam", "Peelamedu to Chettipalayam via Gandhipuram" },
                { "201: Bharathiyar University to Coimbatore Junction", "Bharathiyar University to Coimbatore Junction" },
                { "201R: Coimbatore Junction to Bharathiyar University", "Coimbatore Junction to Bharathiyar University" },
                { "202: Vellalore to Gandhipuram", "Vellalore to Gandhipuram via Singanallur" },
                { "202R: Gandhipuram to Vellalore", "Gandhipuram to Vellalore via Singanallur" },
                { "203: Kalapatti to Ukkadam", "Kalapatti to Ukkadam via Peelamedu" },
                { "203R: Ukkadam to Kalapatti", "Ukkadam to Kalapatti via Peelamedu" },
                { "204: Kuniyamuthur to Gandhipuram", "Kuniyamuthur to Gandhipuram via Perur" },
                { "204R: Gandhipuram to Kuniyamuthur", "Gandhipuram to Kuniyamuthur via Perur" },
                { "205: Edayarpalayam to RS Puram", "Edayarpalayam to RS Puram" },
                { "205R: RS Puram to Edayarpalayam", "RS Puram to Edayarpalayam" },
                { "206: Saravanampatty to Peelamedu (Express)", "Saravanampatty to Peelamedu Express" },
                { "206R: Peelamedu to Saravanampatty (Express)", "Peelamedu to Saravanampatty Express" },
                { "207: Pappampatti to Singanallur", "Pappampatti to Singanallur via Kalapatti" },
                { "207R: Singanallur to Pappampatti", "Singanallur to Pappampatti via Kalapatti" },
                { "208: Keeranatham to Gandhipuram", "Keeranatham to Gandhipuram via Avinashi Road" },
                { "208R: Gandhipuram to Keeranatham", "Gandhipuram to Keeranatham via Avinashi Road" },
                { "209: Thondamuthur to Town Hall", "Thondamuthur to Town Hall via Vadavalli" },
                { "209R: Town Hall to Thondamuthur", "Town Hall to Thondamuthur via Vadavalli" },
                { "210: Marudamalai to Coimbatore Junction", "Marudamalai to Coimbatore Junction" },
                { "210R: Coimbatore Junction to Marudamalai", "Coimbatore Junction to Marudamalai" },
                { "211: Eachanari to Gandhipuram", "Eachanari to Gandhipuram via Singanallur" },
                { "211R: Gandhipuram to Eachanari", "Gandhipuram to Eachanari via Singanallur" },
                { "212: Cheran Nagar to Gandhipuram", "Cheran Nagar to Gandhipuram via Peelamedu" },
                { "212R: Gandhipuram to Cheran Nagar", "Gandhipuram to Cheran Nagar via Peelamedu" },
                { "213: Goldwins to RS Puram", "Goldwins to RS Puram via Singanallur" },
                { "213R: RS Puram to Goldwins", "RS Puram to Goldwins via Singanallur" },
                { "214: Sulur to Ukkadam (Long)", "Sulur to Ukkadam Long Service" },
                { "214R: Ukkadam to Sulur (Long)", "Ukkadam to Sulur Long Service" },
                { "215: Sowripalayam to Gandhipuram", "Sowripalayam to Gandhipuram" },
                { "215R: Gandhipuram to Sowripalayam", "Gandhipuram to Sowripalayam" },
                { "216: Nanjundapuram to Gandhipuram", "Nanjundapuram to Gandhipuram via Trichy Road" },
                { "216R: Gandhipuram to Nanjundapuram", "Gandhipuram to Nanjundapuram via Trichy Road" },
                { "217: Krishnasamy Nagar to RS Puram", "Krishnasamy Nagar to RS Puram" },
                { "217R: RS Puram to Krishnasamy Nagar", "RS Puram to Krishnasamy Nagar" },
                { "218: Kurumbapalayam to Peelamedu", "Kurumbapalayam to Peelamedu via Kavundampalayam" },
                { "218R: Peelamedu to Kurumbapalayam", "Peelamedu to Kurumbapalayam via Kavundampalayam" },
                { "219: Siddhapudur to Singanallur", "Siddhapudur to Singanallur via Trichy Road" },
                { "219R: Singanallur to Siddhapudur", "Singanallur to Siddhapudur via Trichy Road" },
                { "220: Gandhipuram to Kinathukadavu", "Gandhipuram to Kinathukadavu via Madukkarai" },
                { "220R: Kinathukadavu to Gandhipuram", "Kinathukadavu to Gandhipuram via Madukkarai" }
        };
        for (String[] def : routeDefs) {
            routeRepository.save(newRoute(def[0], 5.0 + (Math.random() * 25)));
        }
    }

    private void createBuses(BusRepository busRepository) {
        Random rand = new Random(42);
        for (int i = 1; i <= 120; i++) {
            int capacity = 40 + rand.nextInt(20);
            Bus bus = newBus(String.format("TN-38-%04d", 1000 + i), capacity);
            if (i % 3 == 0) {
                bus.setFemaleFree(true);
            }
            busRepository.save(bus);
        }
    }

    private void createRouteStops(
            RouteRepository routeRepository,
            StopRepository stopRepository,
            RouteStopRepository routeStopRepository) {

        List<Stop> allStops = stopRepository.findAll();
        if (allStops.isEmpty())
            return;
        List<Route> routes = routeRepository.findAll();
        if (routes.isEmpty())
            return;

        // Check if already seeded
        if (!routeStopRepository.findByRouteIdOrderByStopOrder(routes.get(0).getId()).isEmpty()) {
            return;
        }

        java.util.HashMap<String, Stop> stopMap = new java.util.HashMap<>();
        for (Stop s : allStops) {
            stopMap.put(s.getName(), s);
        }

        // Define sequences for pairs of routes (forward and reverse)
        String[][] routeSequences = {
                // 101: Gandhipuram to Singanallur
                { "Gandhipuram", "Race Course", "Ramanathapuram", "Avinashi Road", "Peelamedu", "Singanallur" },
                // 102: Gandhipuram to RS Puram
                { "Gandhipuram", "Town Hall", "DB Road", "Ukkadam", "RS Puram" },
                // 103: Gandhipuram to Ukkadam
                { "Gandhipuram", "Park Gate", "Lakshmi Mills", "Selvapuram", "Ukkadam" },
                // 104: Gandhipuram to Coimbatore Junction
                { "Gandhipuram", "Town Hall", "Coimbatore North", "DB Road", "Coimbatore Junction" },
                // 105: Saibaba Colony to Peelamedu
                { "Saibaba Colony", "Ganapathy", "Mettupalayam Road", "Race Course", "Peelamedu" },
                // 106: Gandhipuram to Sulur
                { "Gandhipuram", "Peelamedu", "Coimbatore Airport", "Sulur" },
                // 107: Ukkadam to Peelamedu
                { "Ukkadam", "Vasanth Nagar", "Ramanathapuram", "SITRA", "Singanallur", "Peelamedu" },
                // 108: RS Puram to Singanallur
                { "RS Puram", "Ukkadam", "Krishnasamy Nagar", "Nanjundapuram", "Ramanathapuram", "Singanallur" },
                // 109: Podanur Junction to Gandhipuram
                { "Podanur Junction", "Palamalai Road", "Ukkadam", "Lakshmi Mills", "Gandhipuram" },
                // 110: Vadavalli to Gandhipuram
                { "Vadavalli", "Pattanam", "Thanneer Pandal", "RS Puram", "Gandhipuram" },
                // 111: Ganapathy to Coimbatore Junction
                { "Ganapathy", "Saibaba Colony", "Race Course", "CIT Nagar", "Town Hall", "Coimbatore Junction" },
                // 112: Kovaipudur to Gandhipuram
                { "Kovaipudur", "Sundarapuram", "Kuniyamuthur", "Perur", "RS Puram", "Gandhipuram" },
                // 113: Kavundampalayam to Peelamedu
                { "Kavundampalayam", "Koundampalayam", "Edayarpalayam", "Peelamedu" },
                // 114: Saravanampatty to Gandhipuram
                { "Saravanampatty", "Chinnavedampatti", "Kalapatti", "Edayarpalayam", "Nehru Nagar", "Gandhipuram" },
                // 115: Madukkarai to Gandhipuram
                { "Madukkarai", "Kanjikode", "Kuniyamuthur", "Perur", "Podanur Junction", "Ukkadam", "Gandhipuram" },
                // 116: Thudiyalur to RS Puram
                { "Thudiyalur", "Pooluvapatti", "Ganapathy", "Mettupalayam Road", "Saibaba Colony", "RS Puram" },
                // 117: Chinnavedampatti to Singanallur
                { "Chinnavedampatti", "Saravanampatty", "Edayarpalayam", "Keeranatham", "Peelamedu", "Singanallur" },
                // 118: Ondipudur to Gandhipuram
                { "Ondipudur", "Singanallur", "Ramanathapuram", "Trichy Road", "CIT Nagar", "Gandhipuram" },
                // 119: Airport to Gandhipuram
                { "Coimbatore Airport", "Peelamedu", "Avinashi Road", "Cheran Nagar", "Race Course", "Gandhipuram" },
                // 120: Chettipalayam to Peelamedu
                { "Chettipalayam", "Kurumbapalayam", "Kavundampalayam", "Ganapathy", "Gandhipuram", "Peelamedu" },
                // 201: Bharathiyar University to Coimbatore Junction
                { "Bharathiyar University", "Thudiyalur", "Ganapathy", "Gandhipuram", "Town Hall", "Coimbatore Junction" },
                // 202: Vellalore to Gandhipuram
                { "Vellalore", "Eachanari", "Singanallur", "Ramanathapuram", "Tatabad", "Gandhipuram" },
                // 203: Kalapatti to Ukkadam
                { "Kalapatti", "Edayarpalayam", "Peelamedu", "SITRA", "Singanallur", "Ukkadam" },
                // 204: Kuniyamuthur to Gandhipuram
                { "Kuniyamuthur", "Perur", "Kovaipudur", "RS Puram", "Gandhipuram" },
                // 205: Edayarpalayam to RS Puram
                { "Edayarpalayam", "Kavundampalayam", "Koundampalayam", "Ganapathy", "Saibaba Colony", "RS Puram" },
                // 206: Saravanampatty to Peelamedu Express
                { "Saravanampatty", "Kalapatti", "Peelamedu" },
                // 207: Pappampatti to Singanallur
                { "Pappampatti", "Saravanampatty", "Kalapatti", "Edayarpalayam", "Peelamedu", "Singanallur" },
                // 208: Keeranatham to Gandhipuram
                { "Keeranatham", "Cheran Nagar", "AvinashiRoad Signal", "Goldwins", "Race Course", "Gandhipuram" },
                // 209: Thondamuthur to Town Hall
                { "Thondamuthur", "Vadavalli", "Chettipalayam", "RS Puram", "Town Hall" },
                // 210: Marudamalai to Coimbatore Junction
                { "Marudamalai", "Kurumbapalayam", "Kavundampalayam", "Ganapathy", "Gandhipuram", "Coimbatore Junction" },
                // 211: Eachanari to Gandhipuram
                { "Eachanari", "Vellalore", "Singanallur", "Ramanathapuram", "Race Course", "Gandhipuram" },
                // 212: Cheran Nagar to Gandhipuram
                { "Cheran Nagar", "Keeranatham", "Peelamedu", "Avinashi Road", "Race Course", "Gandhipuram" },
                // 213: Goldwins to RS Puram
                { "Goldwins", "Ondipudur", "Singanallur", "Ramanathapuram", "DB Road", "RS Puram" },
                // 214: Sulur to Ukkadam
                { "Sulur", "Coimbatore Airport", "Peelamedu", "Ramanathapuram", "Singanallur", "Nanjundapuram", "Ukkadam" },
                // 215: Sowripalayam to Gandhipuram
                { "Sowripalayam", "Krishnasamy Nagar", "Trichy Road", "Rathinapuri", "CIT Nagar", "Gandhipuram" },
                // 216: Nanjundapuram to Gandhipuram
                { "Nanjundapuram", "Trichy Road", "Vasanth Nagar", "Avichi School", "Siddhapudur", "Gandhipuram" },
                // 217: Krishnasamy Nagar to RS Puram
                { "Krishnasamy Nagar", "Sowripalayam", "Nanjundapuram", "Ponnurunni", "RS Puram" },
                // 218: Kurumbapalayam to Peelamedu
                { "Kurumbapalayam", "Kavundampalayam", "Koundampalayam", "Edayarpalayam", "Peelamedu" },
                // 219: Siddhapudur to Singanallur
                { "Siddhapudur", "Rathinapuri", "Trichy Road", "Nanjundapuram", "Sowripalayam", "Singanallur" },
                // 220: Gandhipuram to Kinathukadavu
                { "Gandhipuram", "RS Puram", "Ukkadam", "Podanur Junction", "Madukkarai", "Kanjikode", "Kinathukadavu" }
        };

        for (int i = 0; i < routeSequences.length; i++) {
            if (i * 2 + 1 >= routes.size())
                break;
            Route forward = routes.get(i * 2);
            Route reverse = routes.get(i * 2 + 1);
            String[] seq = routeSequences[i];

            // Forward
            for (int j = 0; j < seq.length; j++) {
                Stop s = stopMap.get(seq[j]);
                if (s != null) {
                    RouteStop rs = new RouteStop();
                    rs.setRoute(forward);
                    rs.setStop(s);
                    rs.setStopOrder(j + 1);
                    routeStopRepository.save(rs);
                }
            }
            // Reverse
            for (int j = 0; j < seq.length; j++) {
                Stop s = stopMap.get(seq[seq.length - 1 - j]);
                if (s != null) {
                    RouteStop rs = new RouteStop();
                    rs.setRoute(reverse);
                    rs.setStop(s);
                    rs.setStopOrder(j + 1);
                    routeStopRepository.save(rs);
                }
            }
        }
    }

    private Stop newStop(String name, double latitude, double longitude) {
        Stop stop = new Stop();
        stop.setName(name);
        stop.setLatitude(latitude);
        stop.setLongitude(longitude);
        return stop;
    }

    private Route newRoute(String routeName, double distanceKm) {
        Route route = new Route();
        route.setRouteName(routeName);
        route.setDistanceKm(distanceKm);
        return route;
    }

    private Bus newBus(String busNumber, int capacity) {
        Bus bus = new Bus();
        bus.setBusNumber(busNumber);
        bus.setCapacity(capacity);
        return bus;
    }
}
