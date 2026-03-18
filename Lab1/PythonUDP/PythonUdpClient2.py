import socket;
from time import sleep;

serverIP = "127.0.0.1"
serverPort = 9008
msg_bytes = (300).to_bytes(4, byteorder='little')

print('PYTHON UDP CLIENT')
client = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)
client.sendto(msg_bytes, (serverIP, serverPort))

buff = []

print('PYTHON UDP SERVER')

while True:
    buff, address = client.recvfrom(1024)
    num = int.from_bytes(buff, byteorder='big')
    print("python udp server received msg: " + str(num))
    sleep(1)

    msg_bytes = (num+1).to_bytes(4, byteorder='little')
    client.sendto(msg_bytes, (serverIP, serverPort))





