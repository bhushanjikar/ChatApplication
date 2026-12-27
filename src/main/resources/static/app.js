const $ = id => document.getElementById(id);
const protocol = location.protocol === 'https:' ? 'wss' : 'ws';

const brokerUrl = name => `${protocol}://${location.host}/ws?name=${encodeURIComponent(name)}`;

let myName = new URLSearchParams(location.search).get('name') || 'Guest';
$('name').value = myName;

const client = new StompJs.Client({ brokerURL: brokerUrl(myName) });

let currentRoom = null;
let roomSubscription = null;

function renderMessage(msg) {
  const time = new Date(msg.timestamp).toLocaleTimeString();
  const li = document.createElement('li');
  if (msg.type === 'JOIN') {
    li.textContent = `[${time}] ${msg.sender} joined the chat`; // textContent blocks HTML injection
  } else if (msg.type === 'PRIVATE') {
    li.textContent = `[${time}] (private) ${msg.sender} -> ${msg.to}: ${msg.content}`;
  } else {
    li.textContent = `[${time}] ${msg.sender}: ${msg.content}`;
  }
  $('messages').appendChild(li);
  $('messages').scrollTop = $('messages').scrollHeight;
}

function joinRoom(roomId) {
  if (!client.connected || !roomId || roomId === currentRoom) return;

  if (roomSubscription) roomSubscription.unsubscribe();
  $('messages').innerHTML = '';
  currentRoom = roomId;

  roomSubscription = client.subscribe(`/topic/rooms/${roomId}`, frame => {
    renderMessage(JSON.parse(frame.body));
  });

  client.publish({
    destination: `/app/addUser/${roomId}`,
    body: JSON.stringify({ sender: myName })
  });
}

client.onConnect = () => {
  $('status').textContent = 'Connected';
  $('send').disabled = false;
  $('sendPrivate').disabled = false;
  // Private messages addressed to this user
  client.subscribe('/user/queue/private', frame => {
    renderMessage(JSON.parse(frame.body));
  });
  joinRoom($('room').value.trim() || 'general');
};

client.onWebSocketClose = () => {
  $('status').textContent = 'Disconnected. Retrying…';
  $('send').disabled = true;
  $('sendPrivate').disabled = true;
  currentRoom = null;
  roomSubscription = null;
};

$('join').addEventListener('click', () => {
  joinRoom($('room').value.trim() || 'general');
});

$('setName').addEventListener('click', async () => {
  const newName = $('name').value.trim();
  if (!newName || newName === myName) return;
  myName = newName;
  client.brokerURL = brokerUrl(myName);
  await client.deactivate();
  client.activate();
});

$('form').addEventListener('submit', event => {
  event.preventDefault();
  const content = $('text').value.trim();
  if (!content || !client.connected || !currentRoom) return;
  client.publish({
    destination: `/app/chat/${currentRoom}`,
    body: JSON.stringify({ sender: myName, content })
  });
  $('text').value = '';
});

$('privateForm').addEventListener('submit', event => {
  event.preventDefault();
  const to = $('privateTo').value.trim();
  const content = $('privateText').value.trim();
  if (!to || !content || !client.connected) return;
  client.publish({
    destination: '/app/private',
    body: JSON.stringify({ to, content })
  });
  renderMessage({ type: 'PRIVATE', sender: myName, to, content, timestamp: new Date().toISOString() });
  $('privateText').value = '';
});

client.activate();
