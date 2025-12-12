const API_URL = '/api/config';
const UPLOAD_URL = '/api/upload-icon';

const configForm = document.getElementById('configForm');
const messageList = document.getElementById('messageList');
const liveRoomUrlInput = document.getElementById('liveRoomUrl');
const iconInput = document.getElementById('iconInput');
const iconPreview = document.getElementById('iconPreview');
const iconBase64Input = document.getElementById('iconBase64');
const toastInfo = document.getElementById('toast');

// 加载配置
async function loadConfig() {
    try {
        const res = await fetch(API_URL);
        const config = await res.json();

        liveRoomUrlInput.value = config.liveRoomUrl || '';

        // 渲染消息列表
        messageList.innerHTML = '';
        if (config.thankMessages) {
            config.thankMessages.forEach(msg => addMessageField(msg));
        }

        // 渲染图标
        if (config.overlayIcon) {
            iconPreview.src = config.overlayIcon;
            iconBase64Input.value = config.overlayIcon;
            iconPreview.style.display = 'block';
        } else {
            iconPreview.style.display = 'none';
        }

    } catch (e) {
        console.error('加载配置失败', e);
        showToast('加载配置失败 ' + e.message);
    }
}

// 添加消息输入框
function addMessageField(value = '') {
    const li = document.createElement('li');
    li.className = 'message-item';

    const input = document.createElement('input');
    input.type = 'text';
    input.className = 'form-control';
    input.value = value;
    input.placeholder = '例如：感谢点赞+1';
    input.required = true;

    const delBtn = document.createElement('button');
    delBtn.type = 'button';
    delBtn.className = 'btn btn-danger';
    delBtn.innerText = '删除';
    delBtn.onclick = () => li.remove();

    li.appendChild(input);
    li.appendChild(delBtn);
    messageList.appendChild(li);
}

// 处理图标上传
iconInput.addEventListener('change', async (e) => {
    const file = e.target.files[0];
    if (!file) return;

    // 前端预览
    const reader = new FileReader();
    reader.onload = (e) => {
        iconPreview.src = e.target.result;
        iconPreview.style.display = 'block';
    }
    reader.readAsDataURL(file);

    // 上传到后端
    const formData = new FormData();
    formData.append('file', file);

    try {
        const res = await fetch(UPLOAD_URL, {
            method: 'POST',
            body: formData
        });

        if (res.ok) {
            const data = await res.json();
            iconBase64Input.value = data.url; // 虽然叫url，其实我们存的是base64
        } else {
            showToast('图标上传失败');
        }
    } catch (e) {
        console.error(e);
        showToast('图标上传出错');
    }
});

// 保存配置
configForm.addEventListener('submit', async (e) => {
    e.preventDefault();

    // 收集消息列表
    const messages = [];
    messageList.querySelectorAll('input').forEach(input => {
        if (input.value.trim()) {
            messages.push(input.value.trim());
        }
    });

    const config = {
        liveRoomUrl: liveRoomUrlInput.value.trim(),
        thankMessages: messages,
        overlayIcon: iconBase64Input.value
    };

    try {
        const res = await fetch(API_URL, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(config)
        });

        if (res.ok) {
            showToast('保存成功！直播间监听已更新');
        } else {
            showToast('保存失败');
        }
    } catch (e) {
        showToast('保存出错: ' + e.message);
    }
});

function showToast(msg) {
    toastInfo.innerText = msg;
    toastInfo.classList.add('show');
    setTimeout(() => toastInfo.classList.remove('show'), 3000);
}

// 初始化
loadConfig();
