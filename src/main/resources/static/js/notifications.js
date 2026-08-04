/**
 * Shared notification badges + browser push alerts for Eternal Ties.
 */
window.EternalNotifications = (function () {
  let summary = { unreadMessages: 0, pendingIncomingRequests: 0, totalBadgeCount: 0 };
  let stompClient = null;
  let currentUserId = null;
  let onMessageCallback = null;
  let onRequestCallback = null;

  function getToken() {
    return localStorage.getItem("token");
  }

  function authHeaders() {
    return {
      "Content-Type": "application/json",
      "Authorization": "Bearer " + getToken()
    };
  }

  function badgeHtml(count) {
    if (!count || count <= 0) return "";
    const label = count > 99 ? "99+" : String(count);
    return `<span class="et-badge ml-auto min-w-[20px] h-5 px-1.5 rounded-full bg-[#48000b] text-white text-[11px] font-bold flex items-center justify-center">${label}</span>`;
  }

  function applyBadges() {
    document.querySelectorAll("[data-badge-messages]").forEach(el => {
      let badge = el.querySelector(".et-badge-messages");
      if (!badge) {
        badge = document.createElement("span");
        badge.className = "et-badge-messages";
        el.appendChild(badge);
      }
      badge.innerHTML = badgeHtml(summary.unreadMessages);
    });

    document.querySelectorAll("[data-badge-requests]").forEach(el => {
      let badge = el.querySelector(".et-badge-requests");
      if (!badge) {
        badge = document.createElement("span");
        badge.className = "et-badge-requests";
        el.appendChild(badge);
      }
      badge.innerHTML = badgeHtml(summary.pendingIncomingRequests);
    });

    document.querySelectorAll("[data-badge-total]").forEach(el => {
      let badge = el.querySelector(".et-badge-total");
      if (!badge) {
        badge = document.createElement("span");
        badge.className = "et-badge-total";
        el.appendChild(badge);
      }
      badge.innerHTML = badgeHtml(summary.totalBadgeCount);
    });

    if (summary.totalBadgeCount > 0) {
      document.title = `(${summary.totalBadgeCount}) Eternal Ties`;
    } else if (document.title.startsWith("(")) {
      document.title = document.title.replace(/^\(\d+\)\s*/, "");
    }
  }

  async function requestBrowserPermission() {
    if (!("Notification" in window)) return false;
    if (Notification.permission === "granted") return true;
    if (Notification.permission === "denied") return false;
    const result = await Notification.requestPermission();
    return result === "granted";
  }

  function showBrowserNotification(title, body, url) {
    if (!("Notification" in window) || Notification.permission !== "granted") return;
    if (!document.hidden) return;

    const notification = new Notification(title, {
      body,
      icon: "https://lh3.googleusercontent.com/aida-public/AB6AXuAbw-HIa4xJnc3Ff1XLHfxdE0yO5xLxoP7OUDy7-usf-cgVtQj6d1DnjWvqcn4cunGfWFnfvy0QI4ThPF2C_k5zQhgn0Qu8ohTJcpL5SG9M3vUutetSjtujpWVoguf77MnOtBWqDON1YuhCpwRv3oQFNyhyyC74edneAPw4pUBtF4hkD2o3qG5AMoJQ04UVRyuEAiZv5xl3QjktbNsuaPITyTPo5ozbyV0xHkb8hsq0VtFIJkEFY1Y3xupR897j8t03vsaSPRO0ABnh"
    });

    notification.onclick = () => {
      window.focus();
      if (url) window.location.href = url;
      notification.close();
    };
  }

  async function refreshSummary() {
    const token = getToken();
    if (!token) return summary;

    const res = await fetch("/api/notifications/summary", { headers: authHeaders() });
    if (!res.ok) return summary;

    summary = await res.json();
    applyBadges();
    return summary;
  }

  function connectWebSocket(userId) {
    if (!userId || typeof SockJS === "undefined" || typeof Stomp === "undefined") return;
    currentUserId = userId;

    if (stompClient && stompClient.connected) {
      stompClient.disconnect();
    }

    const socket = new SockJS("/ws");
    stompClient = Stomp.over(socket);
    stompClient.debug = () => {};

    stompClient.connect(
      { Authorization: "Bearer " + getToken() },
      () => {
        stompClient.subscribe(`/topic/user/${userId}/notifications`, frame => {
          summary = JSON.parse(frame.body);
          applyBadges();
        });

        stompClient.subscribe(`/topic/user/${userId}/messages`, frame => {
          const message = JSON.parse(frame.body);
          refreshSummary();
          if (onMessageCallback) onMessageCallback(message);
          showBrowserNotification(
            "New message from " + (message.senderName || "a match"),
            message.content,
            `/messages?conversation=${message.conversationId}`
          );
        });

        stompClient.subscribe(`/topic/user/${userId}/requests`, frame => {
          const request = JSON.parse(frame.body);
          refreshSummary();
          if (onRequestCallback) onRequestCallback(request);
          if (request.status === "PENDING" && request.direction === "INCOMING") {
            showBrowserNotification(
              "New connection request",
              `${request.senderName} wants to connect with you`,
              "/dashboard"
            );
          }
        });
      },
      () => setTimeout(() => connectWebSocket(userId), 3000)
    );
  }

  async function init(options = {}) {
    onMessageCallback = options.onMessage || null;
    onRequestCallback = options.onRequest || null;

    const token = getToken();
    if (!token) return summary;

    await requestBrowserPermission();

    let userId = options.userId;
    if (!userId) {
      const res = await fetch("/api/user/me", { headers: authHeaders() });
      if (!res.ok) return summary;
      const user = await res.json();
      userId = user.id;
    }

    await refreshSummary();
    connectWebSocket(userId);
    return summary;
  }

  async function markConversationRead(conversationId) {
    const res = await fetch(`/api/conversations/${conversationId}/read`, {
      method: "POST",
      headers: authHeaders()
    });
    if (res.ok) {
      summary = await res.json();
      applyBadges();
    }
    return summary;
  }

  function getSummary() {
    return summary;
  }

  return {
    init,
    refreshSummary,
    markConversationRead,
    showBrowserNotification,
    requestBrowserPermission,
    getSummary,
    applyBadges
  };
})();
