# 🚕 RideFlow — A Production-Grade Uber-Like Backend  
*(Monolithic, Spring Boot)*

RideFlow is a cleanly-architected, production-style backend for a ride-hailing platform.  
It focuses on secure ride lifecycle, strategy-driven business rules, and event-driven post-ride processing — not just CRUD.

---

## 🌟 Why RideFlow stands out (Main Highlights)

- ✅ Single account → multiple roles (Rider + Driver in one user)
- 🛡️ Secure ride start using OTP + Redis + Email
- 🧠 Strategy pattern for core business logic
  - Fare calculation
  - Driver matching
  - Payments
- 🗺️ Real road distance using OSRM (not straight-line distance)
- 💳 Dual payment flows (Wallet + Cash) with correct platform commission settlement
- ⚖️ Cash rides protected by a minimum driver wallet balance rule
- ⚡ Asynchronous rating system using Kafka
- 🚀 O(1) rating aggregation using `ratingSum / totalRatings`
- 🌍 PostGIS powered geo queries for nearest drivers
- 🧩 Designed for scalability, extensibility and real-world constraints

---

## 🏗 Project Type

Monolithic Spring Boot application

---

## 🧱 Tech Stack

- Java, Spring Boot
- Spring Data JPA / Hibernate
- Spring Security
- PostgreSQL + PostGIS
- Redis (OTP storage)
- Apache Kafka (asynchronous rating aggregation)
- OSRM public routing API
- Java Mail Sender
- ModelMapper

---

## 👤 User & Role Model

### User signup

User registers with:

- name
- email
- password

On signup:

- user is automatically assigned the role → **RIDER**

---

### Roles

- RIDER
- DRIVER

A single user can have both roles.

This allows a driver to:

- stop driving at any time
- still continue using the app as a rider

---

### 🛂 Driver onboarding

Only **ADMIN** can onboard a driver by assigning the **DRIVER** role.

---

## 🔐 Authentication

Authentication is handled using Spring Security.

The authenticated user is resolved from:
```java
SecurityContextHolder.getContext()
        .getAuthentication()
        .getPrincipal();
```

All rider and driver identities are derived from this authenticated User.

---

## 🚶 Rider Journey

### Request a ride
```json
{
  "pickupLocation": {
    "coordinates": [74.221323, 28.33423123]
  },
  "dropOffLocation": {
    "coordinates": [74.1213, 28.234123]
  },
  "paymentMethod": "WALLET"
}
```

**Supported payment methods**

- WALLET
- CASH

**Rider request flow**

Get authenticated rider  
→ create RideRequest (PENDING)  
→ calculate fare using Fare Strategy Engine  
→ store ride request  
→ select driver matching strategy  
→ find matching drivers

**Rider can cancel a ride**

- Only for his own ride
- Only when ride is in CONFIRMED state

**Rider can view**

- profile
- average rating
- paginated ride history

---

## 🚗 Driver Journey

### Accept a ride

Driver accepts using only:

- rideRequestId

**Checks**

- ride request must be PENDING
- driver must be available

**Flow**

driver availability = false  
→ create Ride  
→ ride status = CONFIRMED

---

### 📍 Driver arrived – secure OTP flow

Generate OTP  
→ store OTP in Redis (5 minutes)  
→ send OTP to rider registered email  
→ ride status = OTP_SENT

**Redis key:**
```
RIDE_OTP:<rideId>
```

---

### ▶️ Start ride (OTP verification)

Driver sends:

- rideId
- otp

**Checks**

- driver owns the ride
- ride status = OTP_SENT
- OTP exists in Redis
- OTP matches

**Then**

delete OTP from Redis  
→ set startedAt  
→ ride status = ONGOING  
→ create payment record

---

### ⏹ End ride

**Checks**

- only assigned driver
- ride status must be ONGOING

**Then**

set endedAt  
→ ride status = ENDED  
→ driver availability = true  
→ trigger payment settlement

---

### ❌ Driver can cancel

Only in CONFIRMED state

**👤 Driver can view**

- profile
- vehicle id
- availability
- average rating
- paginated ride history

---

## 🧾 Ride lifecycle

**RideRequest**

- created by rider
- statuses:
  - PENDING
  - CONFIRMED

**Ride**

- created after driver accepts
- statuses:
  - CONFIRMED
  - OTP_SENT
  - ONGOING
  - ENDED
  - CANCELLED

---

## 🗺 Real distance using OSRM

The system uses OSRM to calculate actual road distance:
```
/route/v1/driving/{lng1},{lat1};{lng2},{lat2}
```

Distance (in km) is used by:

- fare calculation strategies
- pricing logic

---

## 🧠 Strategy-Driven Business Engine

All core business rules use the Strategy Pattern with Manager layers:

- Fare calculation
- Fare modifiers
- Driver matching
- Payment processing

This avoids large if / else blocks and follows the Open–Closed Principle.

---

## 💰 Fare Calculation Engine

### Base strategies

**✅ Default fare strategy**
```
distance × RIDE_FARE_MULTIPLIER
```

**⚡ Surge pricing strategy**

Used during peak window (18:00 – 21:00):
```
distance × RIDE_FARE_MULTIPLIER × SURGE_FACTOR
```

### 🌧 Fare modifiers

After base fare is calculated, modifiers are applied.

**Rain modifier**
```
fare × 1.2
```

### Fare calculation pipeline
```
Choose DEFAULT or SURGE strategy
        ↓
Apply all FareModifier(s)
        ↓
Round to 2 decimals
```

---

## 🚘 Driver Matching Strategies

**Nearest driver strategy**

- returns nearest available drivers
- top 10 results

**Highest rated driver strategy**

- returns top rated nearby drivers

### Strategy selection
```
If rider average rating > 4.8
    → highest rated driver strategy
Else
    → nearest driver strategy
```

---

## 💳 Payment Strategies

Payment is selected using a strategy manager.

**Supported:**

- WALLET
- CASH

---

### 💼 Wallet payment

Deduct full fare from rider wallet  
→ calculate platform commission  
→ credit remaining amount to driver wallet  
→ mark payment CONFIRMED

**Result:**
```
Rider wallet  -= fare
Driver wallet += (fare − commission)
```

---

### 💵 Cash payment

Rider pays cash directly to the driver.

Inside the system:

calculate platform commission  
→ deduct commission from driver wallet  
→ mark payment CONFIRMED

**Result:**
```
Driver wallet -= commission
```

---

### 🛡️ Important platform safety rule (cash rides)

Only drivers whose wallet balance is above a configured minimum can receive cash ride requests.

**Example:**
```
minimum driver wallet balance = 1000
```

If a rider selects:
```
paymentMethod = CASH
```

then only drivers with:
```
walletBalance ≥ 1000
```

are considered by the driver matching strategy.

This is required because after the ride ends, the platform commission must be deducted from the driver wallet.

---

### 🧾 Driver wallet withdrawal behaviour

When a driver decides to stop driving:

- they can withdraw their entire wallet balance
- they still remain a rider (roles are independent)

---

## 📧 Email + OTP based secure ride start

- OTP is sent to the rider's registered email
- OTP is stored in Redis for 5 minutes
- OTP is deleted after successful verification

**This prevents:**

- fake ride starts
- driver misuse
- accidental ride activation

---

## ⭐ Asynchronous Rating System (Kafka)

The platform supports two-way ratings:

| Who rates | Who gets rated |
|-----------|----------------|
| Rider     | Driver         |
| Driver    | Rider          |

**Rules**

- ride must be ENDED
- one rating per ride
- rating is always derived from the ride itself

---

### 🔁 Rating request flow

**Rider → Driver**

save Rating entity  
→ publish DriverRatingEvent  
→ topic: driver-rating-topic

**Driver → Rider**

save Rating entity  
→ publish RiderRatingEvent  
→ topic: rider-rating-topic

---

### 🔄 Kafka consumers – rating aggregation

**Driver rating consumer**
```
ratingSum += rating
totalRatings += 1
```

**Rider rating consumer**
```
ratingSum += rating
totalRatings += 1
```

---

### 🚀 Efficient average rating design

The system does not store average rating in the database.

Instead, both Driver and Rider store:

- ratingSum
- totalRatings

Average rating is derived dynamically:
```
averageRating = ratingSum / totalRatings
```

**Why this design matters**

- O(1) update per rating
- no aggregation queries
- better concurrency and scalability

Average is computed only when needed:

- profile APIs
- driver matching logic
- business decisions

---

### 🧾 Rating data model

A rating record:

- is always linked to a ride
- stores:
  - rider → driver rating
  - driver → rider rating

---

## 🗃 Database

- PostgreSQL
- PostGIS extension for geo location and nearest-driver queries

---

## 🚀 How to run (local)

1. Start PostgreSQL with PostGIS enabled
2. Start Redis
3. Start Kafka broker
4. Configure application properties
5. Run the Spring Boot application

---

## 🧠 End-to-end architecture
```
Rider requests ride
     ↓
Fare strategy engine
     ↓
Driver matching strategy
     ↓
Driver accepts
     ↓
Ride created
     ↓
Driver arrives → OTP (Redis + Email)
     ↓
OTP verified → ride starts
     ↓
Ride ends
     ↓
Payment strategy (wallet / cash)
     ↓
Rating stored
     ↓
Kafka event
     ↓
Async rating aggregation
```

---

## 📄 License

This project is licensed under the MIT License.

## 🤝 Contributing

Contributions, issues, and feature requests are welcome!

## 👨‍💻 Author

Your Name - [Your GitHub Profile](https://github.com/sheemab7890)
