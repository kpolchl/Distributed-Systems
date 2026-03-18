import socket;

serverIP = "127.0.0.1"
serverPort = 9008
msg = "źółta gęś"

print('PYTHON UDP CLIENT')
client = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)
client.sendto(str.encode(msg, 'utf-8'), (serverIP, serverPort))




