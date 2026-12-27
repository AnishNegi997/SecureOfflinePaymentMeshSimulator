function log(message) {
    const el = document.getElementById("log");
    el.textContent = `[${new Date().toLocaleTimeString()}] ${message}\n` + el.textContent;
}


// 1. SEND PAYMENT
async function sendPayment() {
    try {
        const payment = {
            senderVpa: document.getElementById("senderVpa").value,
            receiverVpa: document.getElementById("receiverVpa").value,
            amount: Number(document.getElementById("amount").value),
            pin: document.getElementById("pin").value,
            senderDevice: "phone-alice"
        };

        if (payment.senderVpa === payment.receiverVpa)
            throw new Error("Sender and receiver cannot be the same");

        if (payment.amount <= 0)
            throw new Error("Enter a valid amount");

        if (!/^\d{6}$/.test(payment.pin))
            throw new Error("PIN must be exactly 6 digits");

        const response = await fetch("/api/demo/send", {
            method: "POST",
            headers: {"Content-Type": "application/json"},
            body: JSON.stringify(payment)
        });

        if (!response.ok) throw new Error("Payment request failed");

        const data = await response.json();

        document.getElementById("result").textContent =
            "Packet created: " + data.packetId;

        log("Packet created: " + data.packetId);
        log("Packet injected into phone-alice");

        document.getElementById("pin").value = "";
        await loadDevices();

    } catch (error) {
        log("Payment error: " + error.message);
    }
}


// 2. LOAD DEVICES
async function loadDevices() {
    try {
        const response = await fetch("/api/mesh/state");
        if (!response.ok) throw new Error("Failed to load devices");

        const data = await response.json();

        document.getElementById("devices").innerHTML =
            data.devices.map(d => `
                <div class="device ${d.hasInternet ? "online" : ""}">
                    <strong>${d.deviceId}</strong>
                    <span class="badge">${d.hasInternet ? "4G ONLINE" : "OFFLINE"}</span>
                    <p>Holding ${d.packetCount} packet(s)</p>
                    <div>${d.packetIds.map(id =>
                `<span class="packet-id">${id}</span>`
            ).join("")}</div>
                </div>
            `).join("");

        document.getElementById("cacheSize").textContent =
            data.idempotencyCacheSize;

    } catch (error) {
        log("Device error: " + error.message);
    }
}


// 3. GOSSIP
async function runGossip() {
    try {
        const response = await fetch("/api/mesh/gossip", {method: "POST"});
        if (!response.ok) throw new Error("Gossip failed");

        const data = await response.json();

        log("Gossip completed: " + data.transfers + " transfers");
        await loadDevices();

    } catch (error) {
        log("Gossip error: " + error.message);
    }
}


// 4. BRIDGE UPLOAD
async function flushBridges() {
    try {
        const response = await fetch("/api/mesh/flush", {method: "POST"});
        if (!response.ok) throw new Error("Bridge upload failed");

        const data = await response.json();

        document.getElementById("uploadCount").textContent =
            data.uploadsAttempted;

        document.getElementById("uploadResults").innerHTML =
            data.results.map(r => {
                const bridge = r.bridgeNode ?? r.bridgeUpload?.bridgeNodeId;
                const packet = r.packetId ?? r.bridgeUpload?.packet?.packetId;
                const outcome = r.outcome ?? r.ingestResultDto?.outcome;

                log(`${bridge}: Packet ${packet}, Status: ${outcome}`);

                return `<p>${bridge} | ${packet} | ${outcome}</p>`;
            }).join("") || "No uploads yet.";

        await refresh();

    } catch (error) {
        log("Bridge error: " + error.message);
    }
}


// 5. ACCOUNTS
async function loadAccounts() {
    try {
        const response = await fetch("/api/accounts");
        if (!response.ok) throw new Error("Failed to load accounts");

        const accounts = await response.json();

        document.getElementById("accounts").innerHTML =
            accounts.map(a => `
                <tr>
                    <td>${a.vpa}</td>
                    <td>${a.holderName}</td>
                    <td class="balance">₹${Number(a.balance).toFixed(2)}</td>
                </tr>
            `).join("");


        // For sender and receiver select
        // fetching sender vpa and receiver vpa
        const senderSelect = document.getElementById("senderVpa");

        // storing previous values as the selection refreshes every 3 seconds
        const prevSender = senderSelect.value;

        // empty
        senderSelect.replaceChildren();

        accounts.forEach(
            account => {
                senderSelect.add(new Option(account.vpa,account.vpa));
            }
        );

        // preserve the selections at automatic refresh
        if(accounts.some( a=>a.vpa === prevSender )){
            senderSelect.value = prevSender;
        }

        updateReceiverOptions();

    } catch (error) {
        log("Accounts error: " + error.message);
    }
}

function updateReceiverOptions() {

    const senderSelect = document.getElementById("senderVpa");
    const receiverSelect = document.getElementById("receiverVpa");

    const selectedSender = senderSelect.value;
    const previousReceiver = receiverSelect.value;

    // Remove sender from receiver options
    const options = Array.from(senderSelect.options)
        .filter(option => option.value !== selectedSender);

    receiverSelect.innerHTML = "";

    options.forEach(option => {
        receiverSelect.add(new Option(option.text, option.value));
    });

    // Preserve receiver selection if still valid
    if (options.some(option => option.value === previousReceiver)) {
        receiverSelect.value = previousReceiver;
    }
}


// 6. TRANSACTIONS
async function loadTransactions() {
    try {
        const response = await fetch("/api/transactions");
        if (!response.ok) throw new Error("Failed to load transactions");

        const transactions = await response.json();

        document.getElementById("transactions").innerHTML =
            transactions.map(t => `
                <tr>
                    <td>${t.id}</td>
                    <td>${t.senderVpa}</td>
                    <td>${t.receiverVpa}</td>
                    <td>₹${Number(t.amount).toFixed(2)}</td>
                    <td class="status-${t.status}">${t.status}</td>
                    <td>${t.bridgeNodeId ?? ""}</td>
                    <td>${t.hopCount ?? ""}</td>
                    <td>${t.settledAt ? new Date(t.settledAt).toLocaleString() : ""}</td>
                </tr>
            `).join("");

    } catch (error) {
        log("Transactions error: " + error.message);
    }
}


// 7. RESET
async function resetMesh() {
    try {
        const response = await fetch("/api/mesh/reset", {method: "POST"});
        if (!response.ok) throw new Error("Reset failed");

        document.getElementById("uploadCount").textContent = "0";
        document.getElementById("uploadResults").textContent = "No uploads yet.";

        log("Mesh and idempotency cache cleared");
        await refresh();

    } catch (error) {
        log("Reset error: " + error.message);
    }
}


// 8. REFRESH DASHBOARD
async function refresh() {
    await Promise.all([
        loadDevices(),
        loadAccounts(),
        loadTransactions()
    ]);
}

refresh();
setInterval(refresh, 3000);