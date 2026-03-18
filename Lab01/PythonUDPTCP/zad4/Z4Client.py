import socket

serverIP = "127.0.0.1"
serverPort = 9008
msg = "PYTHON"

print('PYTHON UDP CLIENT')
client = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)
client.sendto(str.encode(msg, 'utf-8'), (serverIP, serverPort))

buff = []

print('PYTHON UDP SERVER')

while True:
    buff, address = client.recvfrom(1024)

    print("python udp server received msg: " + str(buff))