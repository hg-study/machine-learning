// ============================================================
// 의료 자문 챗봇 (MEDICAL)
// - 응답: { reply, citations[{id,label,score}], status, disclaimer }
// - status 값에 따라 말풍선 색과 아이콘이 달라진다.
// ============================================================
(function () {
	const launcher = document.getElementById('medicalChatLauncher');
	const panel = document.getElementById('medicalChatPanel');
	const closeBtn = document.getElementById('medicalChatClose');
	const bodyEl = panel ? panel.querySelector('.chat-body') : null;
	const inputEl = document.getElementById('medicalChatInput');
	const sendBtn = document.getElementById('medicalChatSend');
	const suggestions = document.getElementById('medicalSuggestions');

	if (!launcher || !panel || !bodyEl || !inputEl || !sendBtn) return;

	//-------------------------------
	// 함수용도: status 값에 맞는 표시 스타일을 고릅니다.
	// - EMERGENCY / REFUSE_DIAGNOSIS 는 눈에 띄게 경고색으로 보여 줍니다.
	//-------------------------------
	function styleFor(status) {
		switch (status) {
			case 'EMERGENCY':
				return { cls: 'med-emergency', badge: ' 응급' };
			case 'REFUSE_DIAGNOSIS':
				return { cls: 'med-refuse', badge: ' 진단 불가' };
			case 'NO_EVIDENCE':
			case 'UNGROUNDED':
				return { cls: 'med-noinfo', badge: ' 자료 없음' };
			case 'ERROR':
				return { cls: 'med-noinfo', badge: ' 오류' };
			default:
				return { cls: '', badge: ' 의학 정보' };
		}
	}

	//-------------------------------
	// 함수용도: 말풍선 하나를 만들어 붙입니다.
	//-------------------------------
	function append(role, text, status) {
		const msg = document.createElement('div');
		msg.className = 'chat-message ' + role;

		if (role === 'bot') {
			const st = styleFor(status);
			if (st.cls) msg.classList.add(st.cls);
			const badge = document.createElement('span');
			badge.className = 'bot-badge';
			badge.textContent = st.badge;
			msg.appendChild(badge);
		}

		const span = document.createElement('span');
		span.textContent = text;
		span.style.whiteSpace = 'pre-wrap';   // 줄바꿈을 그대로 보여 준다
		msg.appendChild(span);

		bodyEl.appendChild(msg);
		bodyEl.scrollTop = bodyEl.scrollHeight;
		return msg;
	}

	//-------------------------------
	// 함수용도: 답변의 근거가 된 자료 목록을 보여 줍니다.
	// - 어떤 자료를 보고 답했는지 사용자가 확인할 수 있어야 합니다(의료 도메인의 기본).
	//-------------------------------
	function appendCitations(citations) {
		if (!Array.isArray(citations) || !citations.length) return;
		const box = document.createElement('div');
		box.className = 'chat-message bot med-cite';

		const title = document.createElement('div');
		title.className = 'med-cite-title';
		title.textContent = ' 참고한 자료 ' + citations.length + '건';
		box.appendChild(title);

		citations.forEach(function (c) {
			const row = document.createElement('div');
			row.className = 'med-cite-row';
			row.textContent = c.label + '  (유사도 ' + c.score + ')';
			box.appendChild(row);
		});

		bodyEl.appendChild(box);
		bodyEl.scrollTop = bodyEl.scrollHeight;
	}

	//-------------------------------
	// 함수용도: 항상 붙는 면책 고지를 보여 줍니다.
	//-------------------------------
	function appendDisclaimer(text) {
		if (!text) return;
		const el = document.createElement('div');
		el.className = 'med-disclaimer';
		el.textContent = text;
		bodyEl.appendChild(el);
		bodyEl.scrollTop = bodyEl.scrollHeight;
	}

	//-------------------------------
	// 함수용도: 시간 제한이 있는 fetch. 의료 답변은 오래 걸려 넉넉히 잡습니다.
	//-------------------------------
	async function fetchWithTimeout(url, options, timeout = 300000) {
		const controller = new AbortController();
		const id = setTimeout(function () { controller.abort(); }, timeout);
		try {
			return await fetch(url, Object.assign({}, options, { signal: controller.signal }));
		} finally {
			clearTimeout(id);
		}
	}

	let busy = false;

	//-------------------------------
	// 함수용도: 질문을 보내고 답을 받아 화면에 그립니다.
	// 실행되는 순서 : 2
	//-------------------------------
	async function send() {
		const text = (inputEl.value || '').trim();
		if (!text || busy) return;

		append('user', text);
		inputEl.value = '';
		busy = true;
		sendBtn.disabled = true;

		const loading = append('bot', '자료를 찾아 답을 만들고 있습니다… (최대 1분)');
		loading.classList.add('loading');

		try {
			const res = await fetchWithTimeout('/api/v1/medical-chat', {
				method: 'POST',
				headers: { 'Content-Type': 'application/json' },
				body: JSON.stringify({ message: text })
			});
			const data = await res.json();
			loading.remove();

			append('bot', data.reply, data.status);
			appendCitations(data.citations);
			appendDisclaimer(data.disclaimer);
		} catch (err) {
			loading.remove();
			append('bot', '응답을 받지 못했습니다. 서버와 Ollama 가 켜져 있는지 확인해 주세요.', 'ERROR');
		} finally {
			busy = false;
			sendBtn.disabled = false;
			inputEl.focus();
		}
	}

	//-------------------------------
	// 함수용도: 추천 질문 버튼을 만듭니다.
	// - 무엇을 물어야 할지 모르는 사용자를 돕고,
	//   동시에 "이런 것은 답할 수 있다"는 범위를 알려 줍니다.
	//-------------------------------
	function renderSuggestions() {
		if (!suggestions) return;
		const items = [
			'COPD 합병증이 뭔가요?',
			'마이코플라즈마 폐렴 치료',
			'항생제 내성이 왜 문제인가요?'
		];
		items.forEach(function (q) {
			const b = document.createElement('button');
			b.className = 'chat-suggestion';
			b.type = 'button';
			b.textContent = q;
			b.addEventListener('click', function () {
				inputEl.value = q;
				send();
			});
			suggestions.appendChild(b);
		});
	}

	//-------------------------------
	// 함수용도: 버튼과 키보드를 연결합니다.
	// 실행되는 순서 : 1
	//-------------------------------
	launcher.addEventListener('click', function () {
		panel.classList.toggle('visible');
		if (panel.classList.contains('visible')) inputEl.focus();
	});
	if (closeBtn) closeBtn.addEventListener('click', function () {
		panel.classList.remove('visible');
	});
	sendBtn.addEventListener('click', send);
	inputEl.addEventListener('keydown', function (e) {
		if (e.key === 'Enter' && !e.isComposing) { e.preventDefault(); send(); }
	});
	document.addEventListener('keydown', function (e) {
		if (e.key === 'Escape') panel.classList.remove('visible');
	});

	renderSuggestions();
})();
