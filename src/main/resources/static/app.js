const $ = id => document.getElementById(id);
const protocol = location.protocol === 'https:' ? 'wss' : 'ws';

const client = new StompJs.Client({ brokerURL: `${protocol}://${location.host}/ws` });

let currentRoom = null;
let roomSubscription = null;

function renderMessage(msg) {
  const time = new Date(msg.timestamp).toLocaleTimeString();
  const li = document.createElement('li');
  li.textContent = msg.type === 'JOIN'
    ? `[${time}] ${msg.sender} joined the chat` // textContent blocks HTML injection
    : `[${time}] ${msg.sender}: ${msg.content}`;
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
    body: JSON.stringify({ sender: $('name').value || 'Guest' })
  });
}

client.onConnect = () => {
  $('status').textContent = 'Connected';
  $('send').disabled = false;
  joinRoom($('room').value.trim() || 'general');
};

client.onWebSocketClose = () => {
  $('status').textContent = 'Disconnected. Retrying…';
  $('send').disabled = true;
  currentRoom = null;
  roomSubscription = null;
};

$('join').addEventListener('click', () => {
  joinRoom($('room').value.trim() || 'general');
});

$('form').addEventListener('submit', event => {
  event.preventDefault();
  const content = $('text').value.trim();
  if (!content || !client.connected || !currentRoom) return;
  client.publish({
    destination: `/app/chat/${currentRoom}`,
    body: JSON.stringify({ sender: $('name').value || 'Guest', content })
  });
  $('text').value = '';
});

client.activate();
