package com.demo.upimesh.controller;

import com.demo.upimesh.dto.InjectedPacketDto;
import com.demo.upimesh.dto.PaymentInstructionDto;
import com.demo.upimesh.model.MeshPacket;
import com.demo.upimesh.model.PaymentInstruction;
import com.demo.upimesh.service.DemoService;
import com.demo.upimesh.service.MeshSimulatorService;
import com.demo.upimesh.service.PaymentInstructionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;

@RestController
@RequestMapping("/api/demo")
public class DemoController {

    private DemoService demoService;
    private PaymentInstructionService paymentInstructionService;
    private MeshSimulatorService meshSimulatorService;
    public DemoController(DemoService demoService,
                          PaymentInstructionService paymentInstructionService,
                          MeshSimulatorService meshSimulatorService){
        this.demoService = demoService;
        this.paymentInstructionService = paymentInstructionService;
        this.meshSimulatorService = meshSimulatorService;
    }

    @PostMapping("/send")
    public ResponseEntity<InjectedPacketDto> demoSend(@RequestBody PaymentInstructionDto requestDto) throws InvalidAlgorithmParameterException, NoSuchPaddingException, IllegalBlockSizeException, NoSuchAlgorithmException, BadPaddingException, InvalidKeyException {

        // 0. create Payment Instruction
        PaymentInstruction paymentInstruction = paymentInstructionService.createPaymentInstruction(requestDto);


        // 1. create meshpacket
        MeshPacket packet = demoService.createPacket(paymentInstruction);

        // 2. start device
        String startDevice = requestDto.getSenderDevice();

        //3. inject packet into the mesh
        InjectedPacketDto packetDto = meshSimulatorService.inject(startDevice,packet);

        return ResponseEntity.ok(packetDto);
    }
}
