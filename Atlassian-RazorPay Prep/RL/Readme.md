Below is a clear, structured **compare & contrast** of the major **rate-limiting algorithms**, with strengths, weaknesses, typical use cases, and how they behave under load.

---

# 🚦 **1. Token Bucket**

![Image](https://www.researchgate.net/publication/366710761/figure/fig4/AS%3A11431281110291714%401672448544331/Token-bucket-algorithm.ppm?utm_source=chatgpt.com)

![Image](https://www.researchgate.net/publication/351452059/figure/fig1/AS%3A1021892089618432%401620649468202/Diagram-representing-token-bucket-algorithm.png?utm_source=chatgpt.com)

### **How it works**

* Tokens accumulate in a bucket at a fixed rate.
* Each request consumes a token.
* If bucket has tokens → request allowed (even bursts).
* If empty → request is rejected or queued.

### **Pros**

* **Allows bursts** up to bucket capacity.
* Smooths traffic but still flexible.
* Very simple to implement.
* Good real-world feel (APIs often need burstiness).

### **Cons**

* Cannot enforce a *strict* average request rate across short windows.
* If bucket is large, burst can be unexpectedly high.

### **Ideal for**

* Public APIs
* Microservices needing burst handling
* Distributed systems allowing short bursts (e.g., downloading assets)

---

# 🪣 **2. Leaky Bucket**

![Image](https://cdncontribute.geeksforgeeks.org/wp-content/uploads/leakyTap-1.png?utm_source=chatgpt.com)

![Image](https://i.pinimg.com/originals/43/d3/ac/43d3ace723f01193afc7043382b967b8.png?utm_source=chatgpt.com)

### **How it works**

* A queue ("bucket") leaks requests at a **constant** fixed rate.
* Incoming requests are enqueued.
* If queue is full → requests dropped.

### **Pros**

* **Produces a perfectly smooth output rate**.
* Ensures predictable downstream load.

### **Cons**

* Bursts are either queued (causing latency) or dropped.
* Not as flexible as token bucket.
* Queue buildup increases latency dramatically.

### **Ideal for**

* Systems requiring steady, predictable request flow
* Network routers
* Backend services with strict throughput constraints

---

# 📏 **3. Fixed Window Counter**

![Image](https://www.rapidseedbox.com/wp-content/uploads/fixed-window-rate-limiting-1024x576.jpg?utm_source=chatgpt.com)

![Image](https://media.geeksforgeeks.org/wp-content/uploads/20240725172949/Fixed-Window-Algorithm.png?utm_source=chatgpt.com)

### **How it works**

* Time is divided into discrete windows (e.g., each minute).
* Each request increments the counter in the current window.
* If count > limit → reject.

### **Pros**

* Very simple to implement.
* Easy to reason about.
* Low memory overhead.

### **Cons**

* **Boundary problem**: requests near window edges allow unintended bursts.

    * Example: 100 requests at 12:00:59 + 100 requests at 12:01:00 → effectively 200 in 1 second.
* Not smooth.

### **Ideal for**

* Low-precision rate limiting
* Admin dashboards or internal endpoints
* When slight unevenness is acceptable

---

# ⏳ **4. Sliding Window Log**

![Image](https://media.geeksforgeeks.org/wp-content/uploads/20240313162126/Sliding-Window-Log-Algorithm.webp?utm_source=chatgpt.com)

![Image](https://media.geeksforgeeks.org/wp-content/uploads/20240725173030/Sliding-Window-Algorithm-768.png?utm_source=chatgpt.com)

### **How it works**

* Stores a timestamp for each request.
* On each request, remove timestamps older than the time window.
* Count remaining timestamps.

### **Pros**

* Very accurate (true sliding window).
* Prevents edge-case burst issues.

### **Cons**

* Memory-heavy at scale (must store every request timestamp).
* Slower (log operations on each request).

### **Ideal for**

* Small-to-medium scale systems needing high accuracy.
* Security-sensitive endpoints (login attempts).
* When you must enforce exact limits.

---

# 🔄 **5. Sliding Window Counter (Hybrid)**

![Image](https://media.geeksforgeeks.org/wp-content/uploads/20240725173030/Sliding-Window-Algorithm-768.png?utm_source=chatgpt.com)

![Image](https://www.code4it.dev/architecture-notes/rate-limiting-algorithms/sliding-window.png?utm_source=chatgpt.com)

### **How it works**

* Uses two fixed windows and interpolates the rate between them.
* A compromise between accuracy and memory efficiency.

### **Pros**

* Much more accurate than fixed window.
* Less memory than sliding logs.
* Smooths out boundary spikes.

### **Cons**

* More complex than fixed-window.
* Still approximate, not perfect.

### **Ideal for**

* Large-scale distributed rate limiting
* API gateways requiring fairness
* Cloud service throttling

---

# 🧠 **6. Concurrency Limiters (Not time-based)**

![Image](https://media.geeksforgeeks.org/wp-content/uploads/20230928165436/Concurrency-Control-Techniques-in-Distributed-Transaction-System.png?utm_source=chatgpt.com)

![Image](https://www.researchgate.net/profile/Gwan-Hwan-Hwang/publication/261466297/figure/fig1/AS%3A670046980415513%401536763057821/Illustration-of-the-concurrency-control-model.png?utm_source=chatgpt.com)

### **How it works**

* Limits *in-flight* requests instead of *request rate*.
* Used to avoid overload on a server by bounding concurrency.

### **Pros**

* Protects systems from saturation.
* Works well with backpressure.

### **Cons**

* Does NOT limit total request rate.

### **Ideal for**

* Databases
* Thread pools
* Services with expensive operations

---

# 🆚 Summary Table — Compare & Contrast

| Algorithm                  | Burst Handling            | Accuracy     | Memory Use | Smooth Output  | Ease of Implement | Typical Use                       |
| -------------------------- | ------------------------- | ------------ | ---------- | -------------- | ----------------- | --------------------------------- |
| **Token Bucket**           | ✔️ Yes                    | Medium       | Low        | Medium         | Easy              | Public APIs, bursty traffic       |
| **Leaky Bucket**           | ⚠️ Limited (queues/drops) | High         | Low–Medium | ✔️ Very smooth | Medium            | Routers, backend load smoothing   |
| **Fixed Window**           | ✔️ Accidental bursts      | Low          | Very low   | Poor           | Very easy         | Simple rate limits                |
| **Sliding Log**            | ✔️ Yes                    | ✔️ Very high | ❌ High     | Good           | Hard              | Security-sensitive endpoints      |
| **Sliding Window Counter** | ✔️ Yes                    | High         | Low        | Good           | Medium            | Large-scale distributed systems   |
| **Concurrency Limits**     | N/A                       | N/A          | Very low   | N/A            | Very easy         | Protecting services from overload |

---

# Recommendations (When to choose what)

* **If you want simple + burst-friendly → Token Bucket**
* **If you want extremely stable throughput → Leaky Bucket**
* **If you want strict accuracy → Sliding Window Log**
* **If you want scalable accuracy → Sliding Window Counter**
* **If you want to protect resources → Concurrency Limiter**

---

If you want, I can also give you:

✅ Code examples in Java, Go, Python, or Redis
✅ Guidance for implementing distributed rate limiting across microservices
✅ A diagram comparing behavior under heavy burst loads

Would you like examples or architecture guidance?
