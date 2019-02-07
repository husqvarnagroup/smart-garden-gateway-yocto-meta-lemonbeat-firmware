#!/usr/bin/perl
use strict;
use warnings;

use POSIX;
use IO::Socket;
use IO::Select;
use IO::Socket::INET6;
use Getopt::Long;
use Config;
use Net::IP;

# Variables
my $status = 1;
my $timeout = 3;
my $retries = 10;
my $firmware_data;
my $size;
my $offset = 0;
my $crc;
my $res;
my @partnerIDs;
my $sock;
my $select;
my $server;
my $datagram;
my $partnerId;
my $partnerIdNew;
my $peerPort;
my $lastAwake = 0; # Last time the device was awake

# Default parameters
my $firmwarePort = 20013;
my $partnerPort = 20007;
my $statusPort = 20015;
my $port = 0;
my $chunk = 256;
my $stayAwake = 300000; # 5 minutes
my $lastStayAwake = 0;
my $converter = '/usr/lib/seluxit/control/converter';
my $transport = "udp";
my $tcp = 0;
my $generate = 0;
my $silent = 0;
my $backoffTime = 0;
my $wakeup = 0;
my $getPartnerFlag = 0;
my $getPartnerCount = 0;
my $wakeupFlag = 0;
my $noping = 0;
my $statusListen = 0;
my $pIndexMin = 2;
my $pIndexMax = 40;
my $maxBackoff = 32;
# If rssi not provided, use default behavior
my $rssi = 100;
# percentage goal will increase by 10 every time it reaches value until 100.
my $goal = 0;
my $gwinterface = '/usr/lib/shadoway/lua/interface.lua';

# Script parameters
my ( $host, $firmware_file );
my $result = GetOptions(
    'device=s'     => \$host,
    'file=s'       => \$firmware_file,
    'chunk:i'      => \$chunk,
    'converter:s'  => \$converter,
    'stayAwake:i'  => \$stayAwake,
    'tcp'          => \$tcp,
    'generate'     => \$generate,
    'silent'       => \$silent,
    'delay:i'      => \$backoffTime,
    'rssi:f'       => \$rssi,
    'wakeup'       => \$wakeup,
    'noping'       => \$noping,
    'statusListen' => \$statusListen,
    ) or exit(1);

# Usage
unless ($host and $firmware_file) {
    print "Usage:\n\n\t$0 -device <ipv6> -file <file>\n";
    print "\t\t-chunk <size> \t\t=>\tChange the default size of the chunk\n";
    print "\t\t-converter <file> \t=>\tSet the link to the converter\n";
    print "\t\t-stayAwake <time> \t=>\tSet the time the device should stay awake\n";
    print "\t\t-tcp\t\t\t=>\tUse TCP instead of UDP\n";
    print "\t\t-generate \t\t=>\tGenerate the CRC or read it from file\n";
    print "\t\t-silent \t\t=>\tDo not print\n";
    print "\t\t-delay <seconds>\t=>\tThe minimum number of seconds between each message\n";
    print "\t\t-rssi <link_quality>\t=>\tThe link quality of the target device\n";
    print "\t\t-wakeup \t\t=>\tWakup the device before updating\n";
    print "\t\t-statusListen \t\t=>\tListen for status when waking device up\n";
    exit(2);
}

my @ips = (`ifconfig ppp0` =~ /inet6 addr: (\S+)\//g);
my $scope = `ip addr show | grep ppp0 | cut -d':' -f1 | tr -d "\n"`;
my $local = $ips[0];
my $radioModuleIp = `ifconfig ppp0 | awk '/inet6 addr:/ {print \$3}' | cut -d / -f1 | sed 's/fe80::106/fc00::6/' | tr -d "\n"`;

# Check transport
if($tcp) {
    $transport = "tcp";
}

# Check converter
if (!-e $converter) {
    error("Converter ($converter) was not found");
}

#Read firmware file
readFirmwareFile();

# Get CRC
if($generate) {
    # Build the crc16 executable if it doesn't exist.
    if (!-f 'crc16') {
        if (-f 'crc16.c' && -f 'crc16.h' && -f 'main.c' ) {
            if( system("which gcc >/dev/null") == 0) {
                info("Compiling crc16");
                system("gcc -O2 -o crc16 crc16.c main.c");
                if ( system("which strip > /dev/null") == 0) {
                    system("strip crc16");
                }
            }
        }
    }

    # Check that the crc16 executable now exists.
    if (!-f 'crc16') {
        error("Cannot build crc16 executable: missing build tools or source.");
    }

    # Calculate CRC
    $crc = "./crc16 $firmware_file";
    $crc = `$crc`;
    chomp($crc);

    # Save crc to file
    open(my $fh, '>', $firmware_file.".checksum");
    print $fh $crc;
    close($fh);
} else {
    # Read CRC from file
    open(my $fh, '<', $firmware_file.".checksum") or
        error("Checksum file is missing (".$firmware_file.".checksum). Use '-generate' to generate it");
    $crc = <$fh>;
    close($fh);
}

# Check if there is a route to the Lemonbeat Dongle
if (system('ip -6 route | grep "default dev ppp" > /dev/null') != 0) {
    info("Adding route to PPP");
    system("sudo ip -6 route add fc::/0 dev ppp0");
    system("sudo ip -6 route add default dev ppp0 metric 1000");
}

# Wakeup device
if ($wakeup) {
    info("Waking up device...");
    wakeupDevice();
}

unless ($noping){
    # Ping device
    if (system("ping6 -I ppp0 -c 1 ".$host." > /dev/null 2>&1") != 0) {
        error("Failed to PING device ($host)");
    }
}

# Check if the device has low link quality
if ($rssi <= 40) {
    $maxBackoff = 4; # Send packets faster and fail faster
    $stayAwake = 45000; # 45 seconds (time for max amount of retries)
}

# Connect to the device
openSocket($host,$firmwarePort);

# Send Init frame
sendInit();

# Init variable
$lastStayAwake = $stayAwake;

#Send data
while(1) {
    if(($offset+$chunk) >= $size) {
        $stayAwake = 5000; # Do not keep the device awake after the last chunk
    }

    my $xml = "<network version=\"1\" xmlns=\"urn:firmware_updatexsd\"><device version=\"1\" go_to_sleep=\"$stayAwake\">";
    $xml .= "<firmware_data offset=\"$offset\"><chunk>";
    for(my $i=$offset; $i<($offset+$chunk) && $i<$size; $i++) {
        $xml .= sprintf("%02x",ord(substr($firmware_data,$i,1)));
    }
    $xml .= "</chunk></firmware_data></device></network>";

    $offset = sendXML($xml);
    if($offset < 0) {
        error_code($offset);
    } elsif($status != 0 && $status != 1 && $status != 6) {
        status();
    }

    $lastStayAwake = $stayAwake;

    #check if we are done
    if($offset == $size) {
        last;
    }

    # Update progress
    progress();

    # Delay between packets
    sleep(getDelayTime());
}

progress();
print "\r\n";

#Start update
#start_update();

#Close socket
close($sock);

exit($res);

####################
#                  #
# Helper Functions #
#                  #
####################

sub start_update {
    my $xml = "<network version=\"1\" xmlns=\"urn:firmware_updatexsd\"><device version=\"1\"><firmware_update_start /></device></network>";
    $timeout = 30;
    $retries = 3;
    $res = 0;
    if(sendXML($xml) != -1 && $status == 1) {
        info("Firmware Update started");
    } else {
        $res = -1;
        status();
    }

}

sub progress{
    my $percent = ($offset/$size)*100;
    if(!$silent) {
        printf("Bytes transfered: %u/%u %%%u\r", $offset, $size, $percent);
    }
    if ($percent >= $goal) {
        my $fh;
        unless (open($fh, '>', $gwinterface)) {
            print "Could not open file '$gwinterface' $!";
            return;
        }
        if ($percent == 100) {
            print $fh "GATEWAY_progress\n$host\n$percent\n";
        }
        else {
            print $fh "GATEWAY_progress\n$host\n$goal\n";
        }
        close $fh;
        $goal += 2;
    }
}

sub info {
    if(!$silent) {
        my ($msg) = @_;
        print "* $msg\n";
    }
}

sub error {
    my ($msg) = @_;
    print "\n*** ERROR: $msg ***\n";
    if($sock) {
        close($sock);
    }
    if($server) {
        close($server);
    }
    exit(-1);
}

sub error_code {
    my ($code) = @_;
    if($code == -1) { error("Can't send to the device") }
    if($code == -2) { error("No time left to send") }
    if($code == -3) { error("No retries left") }
}

sub status{
    if($status == 0)  { error("No reply from device") }
    if($status == 2)  { error("Device is not Initilized") }
    if($status == 3)  { error("Size if too big") }
    if($status == 4)  { error("Checksum do not match") }
    if($status == 5)  { error("Data Overflow") }
    if($status == 6)  { error("Wrong Offset") }
    if($status == 7)  { error("Chunk Size too big") }
    if($status == 8)  { error("Data is missing") }
    if($status == 9)  { error("Chunk size to small") }
    if($status == 10) { error("Package blocked by Application") }
}

sub readFirmwareFile{
    $size = -s $firmware_file;
    my $INFILE;
    open ($INFILE, "<", $firmware_file) or error("Not able to open the file (".$firmware_file.")");
    binmode ($INFILE);
    read ($INFILE, $firmware_data, $size);
    close ($INFILE) or error("Not able to close the file: $firmware_file");
}

sub sendInit{
    my $xml = "<network version=\"1\" xmlns=\"urn:firmware_updatexsd\">";
    $xml   .= "<device version=\"1\" go_to_sleep=\"$stayAwake\">";
    $xml   .= "<firmware_init size=\"$size\" checksum=\"$crc\" firmware_id=\"1\" />";
    $xml   .= "</device></network>";

    if(sendXML($xml) == 0) {
        info("Firmware Upgrade Initialized - ".$size." bytes (".ceil($size/$chunk)." frames) - CRC ".$crc);
        sleep(2);
    } else {
        error("Error in Initialize");
    }
}

sub wakeupDevice{
    my $clientAddr = $host;
    $clientAddr =~ s/fc00::6://;
    $clientAddr = Net::IP::ip_expand_address($clientAddr, 6); # Expand the ipv6 address
    $clientAddr = uc($clientAddr); # Convert string to upper
    $clientAddr =~ tr/://d; # Remove columns
    $partnerId = getPartner($clientAddr);

    #If partner ID empty, create a new ID that is not in the list
    if (!$partnerId)
    {
        #Check the partnerIDs list, start from 2
        for (my $i=$pIndexMin; $i<=$pIndexMax; $i++){
            unless ( grep {$i eq $_} @partnerIDs ){
                    $partnerIdNew = $i;
                    last;
            }
        }
    }

    my $xml = "<network version=\"1\" xmlns=\"urn:partner_informationxsd\">";
    $xml   .= "<device version=\"1\">";
    $xml   .= "<partner_information_set>";
    #If partner ID is empty, use partnerIdNew
    if (!$partnerId){
        $xml   .= "<partner partner_id=\"$partnerIdNew\">";
        $xml   .= "<info type_id=\"13\" number=\"1\" />";
        $xml   .= "<info type_id=\"16\" number=\"3\" />"; #Wake up channel
        $xml   .= "<info type_id=\"19\" hex=\"FC000000000000000006$clientAddr\" />"; #Last 6 bytes of the address with 0s padded so size is 32
    }
    else {
        $xml   .= "<partner partner_id=\"$partnerId\">";
    }
    $xml   .= "<info type_id=\"20\" number=\"$stayAwake\" />";
    $xml   .= "</partner></partner_information_set></device></network>";

    $wakeupFlag = 1;

    #Partner info should be send to the Radio Module
    if(sendXML($xml) != -1 and $status == 12){
        info("Device is now awake");
    }

    #Close the socket if opened
    if($sock) {
        close($sock);
    }
}

sub getPartner{
    my ($partnerIP) = @_;
    $getPartnerCount = 1;
    openSocket($radioModuleIp,$partnerPort);

    #Get the max number of partners the RM can have
    my $xml = "<network xmlns=\"urn:partner_informationxsd\" version=\"1\">";
    $xml   .= "<device version=\"1\">";
    $xml   .= "<partner_information_get_memory />";
    $xml   .= "</device>";
    $xml   .= "</network>";

    sendXML($xml) != -1 or error("Could not get Max number of partners!");

    $getPartnerFlag = 1;

    #Send get all partners from RM
    $xml = "<network xmlns=\"urn:partner_informationxsd\" version=\"1\">";
    $xml   .= "<device version=\"1\">";
    $xml   .= "<partner_information_get />";
    $xml   .= "</device>";
    $xml   .= "</network>";

    if(sendXML($xml) != -1){
        info("Received partner information from Radio Module");
    }
    else{
        error("Could not get partner information from the Radio Module!");
    }

    #Extract the ID corresponding to the $partnerIP
    my $partnerIdResult = `cat reply.xml | tr '>' "\n" | awk '/<partner partner_id/ {printf \$2" "} /<info hex="F/ {print \$2}' | grep $partnerIP | cut -d '"' -f2 | tr -d "\n"`;

    #Get list of IDs that the RM have
    @partnerIDs = `cat reply.xml | tr '>' "\n" | awk '/<partner partner_id/ {printf \$2" "} /<info hex="F/ {print \$2}' | cut -d '"' -f2`;
    chomp(@partnerIDs);

    #Remove the reply after extracting the info
    system("rm reply.xml");

    #No need to close socket as we will use it to wakeup the device!
    return $partnerIdResult;
}

sub listenForStatus{
    #Open socket on UDP 20015
    $server = IO::Socket::INET6->new(LocalPort=>$statusPort,Proto=>"udp") or error("Can't create status listener: $@");

    #While loop is not good if the device is not there (no timeout)
    while ($server->recv($datagram,300,0)) {
      my $ipaddr = $server->peerhost;
      if ( $ipaddr eq $host){
        # Export EXI status response
        open(REPLY, '>status.exi');
        print REPLY $datagram;
        close(REPLY);

        # Convert file to XML
        system("$converter status.exi $statusPort > /dev/null");
        my $statusXML = 'status.xml';
        if (-e $statusXML)
        {
            # Read reply file
            open(my $fh, "<", "status.xml");
            my $xml = <$fh>;
            close($fh);

            # Remove the files after being read
            system("rm status.xml status.exi");

            # Read Status
            $xml =~ /status_report code\="(\d*)/;
            $status = $1;

            # Close socket
            if($server) {
                close($server);
                $server = 0;
            }
            return 1;
        }
      }
    }
}

sub openSocket{
    my $peerHost = $_[0];
    $peerPort = $_[1];

    # Connect to device
    if ($sock = new IO::Socket::INET6(
            LocalHost => "$local",
            LocalScope => $scope,
            PeerAddr => "$peerHost",
            PeerPort => "$peerPort",
            MultiHomed => 1 ,
            Domain => AF_UNSPEC ,
            Proto    => $transport,
            Timeout => 10,
        ))
    {
        if($sock->peerhost() && $sock->peerport()) {
            info("Connected to ".$sock->peerhost()." on port ".$sock->peerport());

            $select = new IO::Select();
            $select->add($sock);
        } else {
            error("No Connection to Device ($peerHost)");
        }
    }
    else
    {
        error("Failed to create socket");
    }
}

sub sendEXI{
    my ($data) = @_;
    my $resend = 0;
    my $reply;

    # Clear status to make sure that we get a new status
    $status = 0;

    while($resend <= $retries) {
        # Send data to socket
        if (! print $sock $data ) {
            # Failed to send, return error
            return -1;
        }

        #If this is a wakeup call start listening on status port
        if ($wakeupFlag){
            #Clear the wakeup flag
            $wakeupFlag = 0;
            if($statusListen){
                #Open socket to listen on UDP port 20015
                return listenForStatus();
            }
            #If we do not listen for status, continue after $timeout
            sleep($timeout);
            return 1;
        }

        # Wait for replay
        my @sockets_ready = $select->can_read($timeout);
        if (scalar(@sockets_ready)){
            # Read reply
            recv($sock, $reply, 300, 0);
            if (length($reply) != 0) {

                # Save the last timestamp device was awake
                $lastAwake = time();

                # Check the current delay
                if($backoffTime > 2) {
                    $backoffTime = $backoffTime - 1;
                }

                # Put reply into file
                open(REPLY, '>reply.exi');
                print REPLY $reply;
                close(REPLY);

                # Convert reply to XML
                $res = system("$converter reply.exi $port > /dev/null");
                my $xmlReply = 'reply.xml';

                if($res == 0 and -e $xmlReply) {
                    # Read reply file
                    open(my $fh, "<", "reply.xml");
                    my $xml = <$fh>;
                    close($fh);

                    if($getPartnerFlag){
                         #We need the reply.xml to determine whether we have the device as a partner
                        system("rm reply.exi");

                        # Clear get partner flag
                        $getPartnerFlag = 0;

                        #Partner info received
                        return 1;
                    }
                    else{
                        # Remove the reply file
                        system("rm reply.exi reply.xml");

                        if($getPartnerCount){
                            # Clear the flag
                            $getPartnerCount = 0;

                            # Read the max number of partners
                            $xml =~ /partner_information_report_memory count\="(\d*)/;
                            $pIndexMax = $1;
                            return 1;
                        }
                        else{
                            # Read Status
                            $xml =~ /status\="(\d*)/;
                            $status = $1;

                            # Read and return offset
                            $xml =~ /expected_offset\="(\d*)/;
                            return $1;
                        }
                    }

                }
            }
        }
        else
        {
            # Muliply backoffTime by 2
            $backoffTime = $backoffTime *2;
            if ($backoffTime > $maxBackoff) {
                $backoffTime = $maxBackoff;
            }
            my $timeElapsed = (time() - $lastAwake)*1000; # Convert to miliseconds
            my $timeLeft = $lastStayAwake - $timeElapsed; # Time before device goes to sleep

            if ($timeLeft <= 2000){
                return -2;
            }

            # Convert timeLeft to seconds
            $timeLeft = int($timeLeft / 1000);

            # Delay is in seconds
            if ($backoffTime > $timeLeft) {
                $backoffTime = $timeLeft - 2; # 2 seconds
            }
        }

        $resend++;

        my $delay = getDelayTime();
        if($delay){
            sleep($delay);
        }
        else
        {
            sleep(1);
        }
    }

    return -3;
}

sub getDelayTime {
    if($backoffTime == 1) { $backoffTime = 2 }
    return int(($backoffTime / 2) + rand($backoffTime / 2));
}

sub sendFile {
    my ($file) = @_;
    my $data = "";

    #Take the port from socket function
    $port = $peerPort;
    # Convert file to EXI
    system("$converter ".$file.".xml $port > /dev/null");

    # Read the EXI
    open(EXI,'<'.$file.".exi") || die $!;
    read(EXI, $data, 300);
    close(EXI);

    # Remove the exi file
    system("rm $file.exi");

    return sendEXI($data);
}

sub sendXML {
    my ($data) = @_;

    # Save the xml to file
    open(XML,'>send.xml');
    print XML $data;
    close(XML);

    # Send the XML file
    my $res = sendFile('send');

    # Remove the xml file
    system("rm send.xml");

    return $res;
}
