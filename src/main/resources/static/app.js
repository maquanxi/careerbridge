const state = {
  phone: localStorage.getItem("career_bridge_phone") || "",
  categories: [],
  positions: [],
  batches: [],
  selectedBatchId: null
};

const $ = (id) => document.getElementById(id);

document.addEventListener("DOMContentLoaded", () => {
  $("loginPhone").value = state.phone;
  $("studentPhone").value = state.phone;
  $("batchDate").value = new Date().toISOString().slice(0, 10);

  $("sendCodeBtn").addEventListener("click", sendCode);
  $("loginBtn").addEventListener("click", login);
  $("logoutBtn").addEventListener("click", logout);
  $("refreshBtn").addEventListener("click", loadDashboard);
  $("categorySelect").addEventListener("change", onCategoryChange);
  $("positionSelect").addEventListener("change", queryBatches);
  $("queryBatchesBtn").addEventListener("click", queryBatches);
  $("applicationForm").addEventListener("submit", submitApplication);
  $("sendChatBtn").addEventListener("click", sendChat);
  $("chatInput").addEventListener("keydown", (event) => {
    if (event.key === "Enter") sendChat();
  });
  document.querySelectorAll("[data-question]").forEach((button) => {
    button.addEventListener("click", () => {
      $("chatInput").value = button.dataset.question;
      sendChat();
    });
  });

  if (state.phone) {
    showApp();
  } else {
    showLogin();
  }
});

async function api(path, options = {}) {
  const response = await fetch(path, {
    headers: {
      "Content-Type": "application/json",
      ...(options.headers || {})
    },
    ...options
  });
  const payload = await response.json();
  if (!response.ok || payload.success === false) {
    throw new Error(payload.message || "请求失败");
  }
  return payload.data;
}

function showLogin() {
  $("loginView").classList.remove("hidden");
  $("appView").classList.add("hidden");
}

function showApp() {
  $("loginView").classList.add("hidden");
  $("appView").classList.remove("hidden");
  $("currentPhone").textContent = state.phone;
  $("studentPhone").value = state.phone;
  loadDashboard();
}

async function sendCode() {
  const phone = $("loginPhone").value.trim();
  if (!phone) return setMessage("loginMessage", "请输入手机号", true);

  try {
    await api("api/auth/send-code", {
      method: "POST",
      body: JSON.stringify({ phone })
    });
    setMessage("loginMessage", "验证码已发送，请注意查收短信。");
    startCountdown(60);
  } catch (error) {
    setMessage("loginMessage", error.message, true);
  }
}

async function login() {
  const phone = $("loginPhone").value.trim();
  const code = $("loginCode").value.trim();
  if (!phone || !code) return setMessage("loginMessage", "请输入手机号和验证码", true);

  try {
    await api("api/auth/check-code", {
      method: "POST",
      body: JSON.stringify({ phone, code })
    });
    state.phone = phone;
    localStorage.setItem("career_bridge_phone", phone);
    setMessage("loginMessage", "");
    showApp();
  } catch (error) {
    setMessage("loginMessage", error.message, true);
  }
}

function logout() {
  localStorage.removeItem("career_bridge_phone");
  state.phone = "";
  showLogin();
}

function startCountdown(seconds) {
  const button = $("sendCodeBtn");
  let remaining = seconds;
  button.disabled = true;
  button.textContent = `${remaining}s`;
  const timer = setInterval(() => {
    remaining -= 1;
    button.textContent = `${remaining}s`;
    if (remaining <= 0) {
      clearInterval(timer);
      button.disabled = false;
      button.textContent = "获取验证码";
    }
  }, 1000);
}

async function loadDashboard() {
  try {
    const [categories, stats, applications] = await Promise.all([
      api("api/categories"),
      api(`api/dashboard?phone=${encodeURIComponent(state.phone)}`),
      api(`api/applications?phone=${encodeURIComponent(state.phone)}`)
    ]);
    state.categories = categories;
    renderCategories();
    renderStats(stats);
    renderApplications(applications);
    await loadPositions();
    setMessage("formMessage", "数据加载完成。");
  } catch (error) {
    setMessage("formMessage", error.message, true);
  }
}

function renderCategories() {
  const select = $("categorySelect");
  select.innerHTML = '<option value="">请选择方向</option>';
  state.categories.forEach((item) => {
    select.insertAdjacentHTML("beforeend", `<option value="${item.id}">${escapeHtml(item.categoryName)}</option>`);
  });
}

async function onCategoryChange() {
  state.selectedBatchId = null;
  await loadPositions();
  renderBatches([]);
}

async function loadPositions() {
  const categoryId = $("categorySelect").value;
  const query = categoryId ? `?categoryId=${encodeURIComponent(categoryId)}` : "";
  state.positions = await api(`api/positions${query}`);
  const select = $("positionSelect");
  select.innerHTML = categoryId ? '<option value="">请选择企业岗位</option>' : '<option value="">请先选择方向</option>';
  state.positions.forEach((item) => {
    const label = `${item.companyName} - ${item.positionName}`;
    select.insertAdjacentHTML("beforeend", `<option value="${item.id}">${escapeHtml(label)}</option>`);
  });
}

async function queryBatches() {
  const positionId = $("positionSelect").value;
  const date = $("batchDate").value;
  state.selectedBatchId = null;
  if (!positionId) {
    renderBatches([]);
    return;
  }
  try {
    const query = new URLSearchParams({ positionId });
    if (date) query.set("date", date);
    state.batches = await api(`api/batches?${query.toString()}`);
    renderBatches(state.batches);
  } catch (error) {
    setMessage("formMessage", error.message, true);
  }
}

function renderBatches(batches) {
  const list = $("batchList");
  if (!batches.length) {
    list.className = "batch-list empty-state";
    list.textContent = "当前条件下暂无可申请批次。";
    return;
  }
  list.className = "batch-list";
  list.innerHTML = "";
  batches.forEach((item) => {
    const node = document.createElement("button");
    node.type = "button";
    node.className = "batch-item";
    node.innerHTML = `
      <div>
        <p class="item-title">${escapeHtml(item.batchDate)} ${periodLabel(item.period)} ${escapeHtml(item.startTime)}-${escapeHtml(item.endTime)}</p>
        <p class="item-meta">渠道：${escapeHtml(item.channel || "待通知")} · 剩余名额：${item.availableQuota}/${item.totalQuota}</p>
      </div>
      <span class="pill">${escapeHtml(item.status)}</span>
    `;
    node.addEventListener("click", () => {
      state.selectedBatchId = item.id;
      document.querySelectorAll(".batch-item").forEach((el) => el.classList.remove("selected"));
      node.classList.add("selected");
    });
    list.appendChild(node);
  });
}

async function submitApplication(event) {
  event.preventDefault();
  if (!state.selectedBatchId) return setMessage("formMessage", "请选择一个可申请批次", true);

  const payload = {
    categoryId: Number($("categorySelect").value),
    positionId: Number($("positionSelect").value),
    batchId: state.selectedBatchId,
    studentName: $("studentName").value.trim(),
    phone: state.phone,
    studentNo: $("studentNo").value.trim(),
    note: $("note").value.trim()
  };

  try {
    await api("api/applications", {
      method: "POST",
      body: JSON.stringify(payload)
    });
    setMessage("formMessage", "内推申请已提交。");
    $("note").value = "";
    state.selectedBatchId = null;
    await queryBatches();
    await loadDashboard();
  } catch (error) {
    setMessage("formMessage", error.message, true);
  }
}

function renderStats(stats) {
  $("statOpenPositions").textContent = stats.openPositions ?? 0;
  $("statBatches").textContent = stats.availableBatches ?? 0;
  $("statApplications").textContent = stats.myApplications ?? 0;
  $("statReferred").textContent = stats.referredApplications ?? 0;
  $("statPending").textContent = stats.pendingApplications ?? 0;
}

function renderApplications(records) {
  const list = $("applicationRecords");
  if (!records.length) {
    list.className = "records-list empty-state";
    list.textContent = "暂无申请记录。";
    return;
  }
  list.className = "records-list";
  list.innerHTML = records.map((item) => `
    <article class="record-item">
      <p class="item-title">${escapeHtml(item.companyName)} - ${escapeHtml(item.positionName)}</p>
      <p class="item-meta">${escapeHtml(item.categoryName)} · ${escapeHtml(item.applicationDate)} ${periodLabel(item.period)} · 排队号 ${item.queueNo ?? "-"}</p>
      <p class="item-meta">状态：${statusLabel(item.status)} · ${escapeHtml(item.auditRemark || "暂无备注")}</p>
    </article>
  `).join("");
}

async function sendChat() {
  const input = $("chatInput");
  const question = input.value.trim();
  if (!question) return;

  appendChat("user", question);
  input.value = "";

  try {
    const data = await api("api/ai/chat", {
      method: "POST",
      body: JSON.stringify({ phone: state.phone, message: question })
    });
    appendChat("assistant", data.answer || "暂无回复");
  } catch (error) {
    appendChat("assistant", error.message);
  }
}

function appendChat(role, text) {
  const log = $("chatLog");
  const bubble = document.createElement("div");
  bubble.className = `chat-bubble ${role}`;
  bubble.textContent = text;
  log.appendChild(bubble);
  log.scrollTop = log.scrollHeight;
}

function setMessage(id, text, isError = false) {
  const node = $(id);
  node.textContent = text;
  node.classList.toggle("error", isError);
}

function periodLabel(period) {
  const labels = { AM: "上午", PM: "下午", EVENING: "晚间" };
  return labels[period] || period || "";
}

function statusLabel(status) {
  const labels = {
    PENDING: "待确认",
    REFERRED: "已内推",
    INTERVIEW: "面试中",
    OFFERED: "已录用",
    REJECTED: "未通过",
    CANCELLED: "已取消"
  };
  return labels[status] || status || "";
}

function escapeHtml(value) {
  return String(value ?? "")
    .replaceAll("&", "&amp;")
    .replaceAll("<", "&lt;")
    .replaceAll(">", "&gt;")
    .replaceAll('"', "&quot;")
    .replaceAll("'", "&#039;");
}
