package com.stwapy.app.data.model

object MockData {

    val fallbackCategories = listOf(
        Category(
            id = "cat-books",
            name = "Books",
            slug = "books",
            description = "Engineering, Medical, Law and Semester Notes",
            icon = "book"
        ),
        Category(
            id = "cat-tools",
            name = "Engineering Tools",
            slug = "engineering-tools",
            description = "Multimeters, breadboards, toolkits and soldering irons",
            icon = "build"
        ),
        Category(
            id = "cat-calculators",
            name = "Calculators",
            slug = "calculators",
            description = "Casio scientific and graphic calculators for exams",
            icon = "calculate"
        ),
        Category(
            id = "cat-electronics",
            name = "Electronics",
            slug = "electronics",
            description = "Earbuds, chargers, monitors, laptops and adapters",
            icon = "devices"
        ),
        Category(
            id = "cat-drafting",
            name = "Drafting Instruments",
            slug = "drafting-instruments",
            description = "Mini drafters, T-scales, drawing boards and compass sets",
            icon = "architecture"
        ),
        Category(
            id = "cat-lab",
            name = "Lab Equipment",
            slug = "lab-equipment",
            description = "Cotton lab coats, goggles, dissection kits & aprons",
            icon = "science"
        ),
        Category(
            id = "cat-accessories",
            name = "Accessories",
            slug = "accessories",
            description = "Backpacks, study lamps, water bottles & desk gear",
            icon = "headphones"
        ),
        Category(
            id = "cat-other",
            name = "Other Products",
            slug = "other-products",
            description = "Bicycles, dorm gym gear and campus essentials",
            icon = "category"
        )
    )

    val fallbackInstitutions = listOf(
        Institution("inst-kiit-univ", "Kalinga Institute of Industrial Technology", "KIIT University", "Khordha", "Bhubaneswar"),
        Institution("inst-soa-iter", "Siksha 'O' Anusandhan (ITER Campus)", "ITER / SOA", "Khordha", "Bhubaneswar"),
        Institution("inst-outr-bbsr", "Odisha University of Technology and Research", "OUTR Bhubaneswar", "Khordha", "Bhubaneswar"),
        Institution("inst-iit-bbsr", "Indian Institute of Technology Bhubaneswar", "IIT Bhubaneswar", "Khordha", "Bhubaneswar"),
        Institution("inst-nit-rkl", "National Institute of Technology Rourkela", "NIT Rourkela", "Sundargarh", "Rourkela"),
        Institution("inst-aiims-bbsr", "All India Institute of Medical Sciences Bhubaneswar", "AIIMS Bhubaneswar", "Khordha", "Bhubaneswar"),
        Institution("inst-vssut-burla", "Veer Surendra Sai University of Technology", "VSSUT Burla", "Sambalpur", "Burla"),
        Institution("inst-silicon", "Silicon University", "Silicon University", "Khordha", "Bhubaneswar"),
        Institution("inst-cvraman", "C. V. Raman Global University", "CV Raman Global Univ", "Khordha", "Bhubaneswar"),
        Institution("inst-ravenshaw", "Ravenshaw University", "Ravenshaw University", "Cuttack", "Cuttack"),
        Institution("inst-utkal-univ", "Utkal University", "Utkal University", "Khordha", "Bhubaneswar"),
        Institution("inst-scb-mch", "S.C.B. Medical College", "SCB Medical College", "Cuttack", "Cuttack"),
        Institution("inst-iit-kgp", "Indian Institute of Technology Kharagpur", "IIT Kharagpur", "Paschim Medinipur", "Kharagpur"),
        Institution("inst-iit-delhi", "Indian Institute of Technology Delhi", "IIT Delhi", "South Delhi", "New Delhi"),
        Institution("inst-iit-bombay", "Indian Institute of Technology Bombay", "IIT Bombay", "Mumbai", "Powai"),
        Institution("inst-iit-madras", "Indian Institute of Technology Madras", "IIT Madras", "Chennai", "Chennai"),
        Institution("inst-bits-pilani", "Birla Institute of Technology and Science Pilani", "BITS Pilani", "Jhunjhunu", "Pilani"),
        Institution("inst-vit-vellore", "Vellore Institute of Technology", "VIT Vellore", "Vellore", "Vellore"),
        Institution("inst-srm-chennai", "SRM Institute of Science and Technology", "SRM Chennai", "Chengalpattu", "Kattankulathur"),
        Institution("inst-dtu-delhi", "Delhi Technological University", "DTU Delhi", "North West Delhi", "Rohini"),
        Institution("inst-nsut-delhi", "Netaji Subhas University of Technology", "NSUT Delhi", "South West Delhi", "Dwarka"),
        Institution("inst-manipal", "Manipal Academy of Higher Education", "MAHE Manipal", "Udupi", "Manipal"),
        Institution("inst-iiit-hyd", "International Institute of Information Technology Hyderabad", "IIIT Hyderabad", "Hyderabad", "Gachibowli"),
        Institution("inst-iiit-bbsr", "International Institute of Information Technology Bhubaneswar", "IIIT Bhubaneswar", "Khordha", "Bhubaneswar"),
        Institution("inst-thapar", "Thapar Institute of Engineering and Technology", "Thapar Patiala", "Patiala", "Patiala")
    )

    val fallbackListings = mutableListOf(
        Listing(
            id = "item-mock-001",
            sellerId = "user-student-001",
            sellerName = "Rohan Patra (KIIT)",
            sellerVerificationStatus = "VERIFIED",
            title = "Higher Engineering Mathematics - B.S. Grewal (44th Ed)",
            description = "In crisp condition, used for 2 semesters. No torn pages, formula sheet intact. Essential for all branches.",
            price = 450.0,
            originalPrice = 850.0,
            isNegotiable = true,
            condition = "LIKE_NEW",
            categoryId = "cat-books",
            categoryName = "Books",
            stateCode = "OD",
            district = "Khordha",
            city = "Bhubaneswar",
            institutionId = "inst-kiit-univ",
            institutionName = "KIIT University",
            meetingArea = "Campus 6 Food Court / Library",
            status = "ACTIVE",
            images = listOf(
                ListingImage(
                    id = "img-mock-01",
                    url = "https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?auto=format&fit=crop&w=600&q=80",
                    isPrimary = true,
                    order = 1
                )
            ),
            viewCount = 312,
            isFavoritedByMe = false,
            createdAt = "2026-10-25T10:00:00Z"
        ),
        Listing(
            id = "item-mock-002",
            sellerId = "user-student-002",
            sellerName = "Priya Nayak (OUTR)",
            sellerVerificationStatus = "VERIFIED",
            title = "Casio FX-991CW Classwiz Scientific Calculator",
            description = "Natural textbook display, QR code equation solver, high-speed calculation engine. Comes with official protective case.",
            price = 950.0,
            originalPrice = 1695.0,
            isNegotiable = false,
            condition = "EXCELLENT",
            categoryId = "cat-calculators",
            categoryName = "Calculators",
            stateCode = "OD",
            district = "Khordha",
            city = "Bhubaneswar",
            institutionId = "inst-outr-bbsr",
            institutionName = "OUTR Bhubaneswar",
            meetingArea = "Mechanical Dept Entrance",
            status = "ACTIVE",
            images = listOf(
                ListingImage(
                    id = "img-mock-02",
                    url = "https://images.unsplash.com/photo-1594980596870-8aa52a78d8cd?auto=format&fit=crop&w=600&q=80",
                    isPrimary = true,
                    order = 1
                )
            ),
            viewCount = 420,
            isFavoritedByMe = true,
            createdAt = "2026-10-26T14:30:00Z"
        ),
        Listing(
            id = "item-mock-003",
            sellerId = "user-student-003",
            sellerName = "Aman Dash (ITER SOA)",
            sellerVerificationStatus = "VERIFIED",
            title = "Omega Mini Drafter with Unbreakable Scale & Clamp",
            description = "Essential for 1st & 2nd year Engineering Graphics. Smooth dual arms, 360-degree protractor head. Includes waterproof bag.",
            price = 280.0,
            originalPrice = 580.0,
            isNegotiable = true,
            condition = "GOOD",
            categoryId = "cat-drafting",
            categoryName = "Drafting Instruments",
            stateCode = "OD",
            district = "Khordha",
            city = "Bhubaneswar",
            institutionId = "inst-soa-iter",
            institutionName = "ITER / SOA",
            meetingArea = "ITER Gate 1 / Central Cafeteria",
            status = "ACTIVE",
            images = listOf(
                ListingImage(
                    id = "img-mock-03",
                    url = "https://images.unsplash.com/photo-1513542789411-b6a5d4f31634?auto=format&fit=crop&w=600&q=80",
                    isPrimary = true,
                    order = 1
                )
            ),
            viewCount = 180,
            isFavoritedByMe = false,
            createdAt = "2026-10-27T08:15:00Z"
        ),
        Listing(
            id = "item-mock-004",
            sellerId = "user-student-004",
            sellerName = "Dr. Subhashree (AIIMS)",
            sellerVerificationStatus = "VERIFIED",
            title = "White Cotton Laboratory Coat (Size 38 / 100% Cotton)",
            description = "High quality thick cotton apron with 3 pockets, knee length, durable buttons. Freshly laundered, no chemical stains.",
            price = 190.0,
            originalPrice = 450.0,
            isNegotiable = false,
            condition = "LIKE_NEW",
            categoryId = "cat-lab",
            categoryName = "Lab Equipment",
            stateCode = "OD",
            district = "Khordha",
            city = "Bhubaneswar",
            institutionId = "inst-aiims-bbsr",
            institutionName = "AIIMS Bhubaneswar",
            meetingArea = "AIIMS Academic Block Foyer",
            status = "ACTIVE",
            images = listOf(
                ListingImage(
                    id = "img-mock-04",
                    url = "https://images.unsplash.com/photo-1584515979956-d9f6e5d09982?auto=format&fit=crop&w=600&q=80",
                    isPrimary = true,
                    order = 1
                )
            ),
            viewCount = 125,
            isFavoritedByMe = false,
            createdAt = "2026-10-28T11:45:00Z"
        ),
        Listing(
            id = "item-mock-005",
            sellerId = "user-student-005",
            sellerName = "Vikram Sen (IIT BBS)",
            sellerVerificationStatus = "VERIFIED",
            title = "Arduino Uno R3 Starter Kit with Sensors & Jumper Wires",
            description = "Complete robotics and IoT kit. Includes breadboard, servo motor, ultrasonic sensor, LCD module, LEDs and USB cable.",
            price = 720.0,
            originalPrice = 1450.0,
            isNegotiable = true,
            condition = "LIKE_NEW",
            categoryId = "cat-tools",
            categoryName = "Engineering Tools",
            stateCode = "OD",
            district = "Khordha",
            city = "Bhubaneswar",
            institutionId = "inst-iit-bbsr",
            institutionName = "IIT Bhubaneswar",
            meetingArea = "Student Activity Center (SAC)",
            status = "ACTIVE",
            images = listOf(
                ListingImage(
                    id = "img-mock-05",
                    url = "https://images.unsplash.com/photo-1553406830-ef2513450d76?auto=format&fit=crop&w=600&q=80",
                    isPrimary = true,
                    order = 1
                )
            ),
            viewCount = 295,
            isFavoritedByMe = true,
            createdAt = "2026-10-28T16:00:00Z"
        ),
        Listing(
            id = "item-mock-006",
            sellerId = "user-student-006",
            sellerName = "Ananya Roy (VSSUT)",
            sellerVerificationStatus = "VERIFIED",
            title = "boAt Airdopes 141 Bluetooth Wireless Earbuds",
            description = "42 hours playback, ENx technology for clear mic calls in hostel dorms, ASAP fast charge. Case in pristine condition.",
            price = 650.0,
            originalPrice = 1290.0,
            isNegotiable = false,
            condition = "EXCELLENT",
            categoryId = "cat-electronics",
            categoryName = "Electronics",
            stateCode = "OD",
            district = "Sambalpur",
            city = "Burla",
            institutionId = "inst-vssut-burla",
            institutionName = "VSSUT Burla",
            meetingArea = "Pulaha Hostel / Canteen",
            status = "ACTIVE",
            images = listOf(
                ListingImage(
                    id = "img-mock-06",
                    url = "https://images.unsplash.com/photo-1590658268037-6bf12165a8df?auto=format&fit=crop&w=600&q=80",
                    isPrimary = true,
                    order = 1
                )
            ),
            viewCount = 310,
            isFavoritedByMe = false,
            createdAt = "2026-10-29T09:20:00Z"
        ),
        Listing(
            id = "item-mock-007",
            sellerId = "user-student-007",
            sellerName = "Debashish (Silicon Univ)",
            sellerVerificationStatus = "VERIFIED",
            title = "Hercules 21-Speed Geared Mountain Bicycle",
            description = "Dual disc brakes, front shock suspension, Shimano gears, water bottle holder. Perfect for campus commuting between hostels.",
            price = 3200.0,
            originalPrice = 7500.0,
            isNegotiable = true,
            condition = "GOOD",
            categoryId = "cat-other",
            categoryName = "Other Products",
            stateCode = "OD",
            district = "Khordha",
            city = "Bhubaneswar",
            institutionId = "inst-silicon",
            institutionName = "Silicon University",
            meetingArea = "Main Campus Gate Parking",
            status = "ACTIVE",
            images = listOf(
                ListingImage(
                    id = "img-mock-07",
                    url = "https://images.unsplash.com/photo-1485965120184-e220f721d03e?auto=format&fit=crop&w=600&q=80",
                    isPrimary = true,
                    order = 1
                )
            ),
            viewCount = 520,
            isFavoritedByMe = false,
            createdAt = "2026-10-29T12:00:00Z"
        ),
        Listing(
            id = "item-mock-008",
            sellerId = "user-student-008",
            sellerName = "Siddharth (NIT RKL)",
            sellerVerificationStatus = "VERIFIED",
            title = "Rechargeable LED Desk Study Lamp with Phone Stand",
            description = "3 light color modes (Warm/White/Natural), touch brightness dimmer, USB charging port. Ideal for late-night hostel exam prep.",
            price = 340.0,
            originalPrice = 799.0,
            isNegotiable = false,
            condition = "LIKE_NEW",
            categoryId = "cat-accessories",
            categoryName = "Accessories",
            stateCode = "OD",
            district = "Sundargarh",
            city = "Rourkela",
            institutionId = "inst-nit-rkl",
            institutionName = "NIT Rourkela",
            meetingArea = "VS Hall of Residence",
            status = "ACTIVE",
            images = listOf(
                ListingImage(
                    id = "img-mock-08",
                    url = "https://images.unsplash.com/photo-1534353436294-0dbd4bdac845?auto=format&fit=crop&w=600&q=80",
                    isPrimary = true,
                    order = 1
                )
            ),
            viewCount = 190,
            isFavoritedByMe = false,
            createdAt = "2026-10-29T15:30:00Z"
        )
    )

    val fallbackSellerOrders = mutableListOf(
        SellerDispatchOrder(
            id = "ORD-OD-9021",
            buyerName = "Sameer Panda",
            buyerCampus = "KIIT University (KP-6 Hostel)",
            productTitle = "Casio Classwiz fx-991CW Calculator",
            productImage = "https://images.unsplash.com/photo-1594980596870-8aa52a78d8cd?auto=format&fit=crop&w=600&q=80",
            price = 950.0,
            status = "PACKING_REQUIRED",
            date = "12 mins ago",
            deliveryOtp = "4819"
        ),
        SellerDispatchOrder(
            id = "ORD-OD-9018",
            buyerName = "Ananya Rath",
            buyerCampus = "OUTR Bhubaneswar (Girls Hostel 1)",
            productTitle = "Engineering Thermodynamics by PK Nag (8th Ed)",
            productImage = "https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?auto=format&fit=crop&w=600&q=80",
            price = 420.0,
            status = "READY_FOR_PICKUP",
            date = "1 hour ago",
            deliveryOtp = "7290"
        ),
        SellerDispatchOrder(
            id = "ORD-OD-9014",
            buyerName = "Biswajit Behera",
            buyerCampus = "IIT Bhubaneswar (Argul Campus)",
            productTitle = "Mini Drafter with Metal Clamp & Cover",
            productImage = "https://images.unsplash.com/photo-1581291518857-4e27b48ff24e?auto=format&fit=crop&w=600&q=80",
            price = 350.0,
            status = "SHIPPED",
            date = "3 hours ago",
            deliveryOtp = "3154"
        )
    )

    val fallbackSellerReturns = mutableListOf(
        SellerReturnItem(
            id = "RET-OD-101",
            orderId = "ORD-OD-8921",
            buyerName = "Indrajit Jena",
            productTitle = "GATE Aerospace Engineering Question Bank 2024-2025",
            reason = "Course syllabus changed by department",
            pickupLocation = "KP-7 Hostel Gate, KIIT University",
            refundAmount = 499.0,
            status = "REVERSE_PICKUP_IN_PROGRESS"
        )
    )

    val fallbackSellerPayouts = mutableListOf(
        SellerPayout(
            id = "PAY-OD-4412",
            amount = 3250.0,
            bankAccount = "HDFC Bank (A/C: **** 4091)",
            utrNumber = "HDFCR52026102199",
            date = "2026-10-21",
            status = "SETTLED"
        ),
        SellerPayout(
            id = "PAY-OD-4390",
            amount = 1800.0,
            bankAccount = "HDFC Bank (A/C: **** 4091)",
            utrNumber = "HDFCR52026101412",
            date = "2026-10-14",
            status = "SETTLED"
        )
    )
}


