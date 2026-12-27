const $ = id => document.getElementById(id);
const protocol = location.protocol === 'https:' ? 'wss' : 'ws';

const client = new StompJs.Client({ brokerURL: `${protocol}://${location.host}/ws` });

client.onConnect = () => {
  $('status').textContent = 'Connected';
  $('send').disabled = false;
  // Listen for broadcasts
  client.subscribe('/topic/messages', frame => {
    const msg = JSON.parse(frame.body);
    const time = new Date(msg.timestamp).toLocaleTimeString();
    const li = document.createElement('li');
    li.textContent = msg.type === 'JOIN'
      ? `[${time}] ${msg.sender} joined the chat` // textContent blocks HTML injection
      : `[${time}] ${msg.sender}: ${msg.content}`;
    $('messages').appendChild(li);
    $('messages').scrollTop = $('messages').scrollHeight;
  });
  // Announce this user's arrival
  client.publish({
    destination: '/app/addUser',
    body: JSON.stringify({ sender: $('name').value || 'Guest' })
  });
};

client.onWebSocketClose = () => {
  $('status').textContent = 'Disconnected. Retrying…';
  $('send').disabled = true;
};

$('form').addEventListener('submit', event => {
  event.preventDefault();
  const content = $('text').value.trim();
  if (!content || !client.connected) return;
  client.publish({
    destination: '/app/chat',
    body: JSON.stringify({ sender: $('name').value || 'Guest', content })
  });
  $('text').value = '';
});

client.activate();
