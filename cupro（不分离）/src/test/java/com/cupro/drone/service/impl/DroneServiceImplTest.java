package com.cupro.drone.service.impl;

import com.cupro.drone.domain.Drone;
import com.cupro.drone.repository.DroneMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DroneServiceImplTest {

    @Mock
    private DroneMapper droneMapper;

    @InjectMocks
    private DroneServiceImpl droneService;

    private Drone sampleDrone;

    @BeforeEach
    void setUp() {
        sampleDrone = new Drone();
        sampleDrone.setId(1L);
        sampleDrone.setModel("Mavic-300");
        sampleDrone.setName("大疆创新 Mavic-300");
        sampleDrone.setManufacturer("大疆创新");
        sampleDrone.setWeight(new BigDecimal("2.50"));
        sampleDrone.setMaxSpeed(new BigDecimal("72.00"));
    }

    @Test
    void shouldReturnAllDrones_whenGetAllDrones() {
        when(droneMapper.selectAll()).thenReturn(Arrays.asList(sampleDrone));

        List<Drone> result = droneService.getAllDrones();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("大疆创新", result.get(0).getManufacturer());
        verify(droneMapper, times(1)).selectAll();
    }

    @Test
    void shouldReturnEmptyList_whenNoDrones() {
        when(droneMapper.selectAll()).thenReturn(Collections.emptyList());

        List<Drone> result = droneService.getAllDrones();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnDrone_whenGetDroneById() {
        when(droneMapper.selectById(1L)).thenReturn(sampleDrone);

        Drone result = droneService.getDroneById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("大疆创新", result.getManufacturer());
        verify(droneMapper, times(1)).selectById(1L);
    }

    @Test
    void shouldReturnNull_whenDroneNotFound() {
        when(droneMapper.selectById(999L)).thenReturn(null);

        Drone result = droneService.getDroneById(999L);

        assertNull(result);
    }

    @Test
    void shouldReturnSearchResults_whenKeywordNotEmpty() {
        when(droneMapper.searchByName("Mavic")).thenReturn(Arrays.asList(sampleDrone));

        List<Drone> result = droneService.searchDrones("Mavic");

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(droneMapper, times(1)).searchByName("Mavic");
    }

    @Test
    void shouldFallbackToGetAll_whenKeywordIsNull() {
        when(droneMapper.selectAll()).thenReturn(Arrays.asList(sampleDrone));

        List<Drone> result = droneService.searchDrones(null);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(droneMapper, times(1)).selectAll();
        verify(droneMapper, never()).searchByName(anyString());
    }

    @Test
    void shouldFallbackToGetAll_whenKeywordIsBlank() {
        when(droneMapper.selectAll()).thenReturn(Arrays.asList(sampleDrone));

        List<Drone> result = droneService.searchDrones("   ");

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(droneMapper, times(1)).selectAll();
        verify(droneMapper, never()).searchByName(anyString());
    }

    @Test
    void shouldAddDroneSuccessfully_whenInsertReturnsPositive() {
        when(droneMapper.insert(any(Drone.class))).thenReturn(1);

        boolean result = droneService.addDrone(sampleDrone);

        assertTrue(result);
        ArgumentCaptor<Drone> captor = ArgumentCaptor.forClass(Drone.class);
        verify(droneMapper, times(1)).insert(captor.capture());
        assertNotNull(captor.getValue().getCreateTime());
        assertNotNull(captor.getValue().getUpdateTime());
    }

    @Test
    void shouldReturnFalse_whenInsertReturnsZero() {
        when(droneMapper.insert(any(Drone.class))).thenReturn(0);

        boolean result = droneService.addDrone(sampleDrone);

        assertFalse(result);
    }

    @Test
    void shouldUpdateDroneSuccessfully_whenUpdateReturnsPositive() {
        when(droneMapper.update(any(Drone.class))).thenReturn(1);

        boolean result = droneService.updateDrone(sampleDrone);

        assertTrue(result);
        ArgumentCaptor<Drone> captor = ArgumentCaptor.forClass(Drone.class);
        verify(droneMapper, times(1)).update(captor.capture());
        assertNotNull(captor.getValue().getUpdateTime());
    }

    @Test
    void shouldReturnFalse_whenUpdateReturnsZero() {
        when(droneMapper.update(any(Drone.class))).thenReturn(0);

        boolean result = droneService.updateDrone(sampleDrone);

        assertFalse(result);
    }

    @Test
    void shouldDeleteDroneSuccessfully_whenDeleteReturnsPositive() {
        when(droneMapper.deleteById(1L)).thenReturn(1);

        boolean result = droneService.deleteDrone(1L);

        assertTrue(result);
        verify(droneMapper, times(1)).deleteById(1L);
    }

    @Test
    void shouldReturnFalse_whenDeleteReturnsZero() {
        when(droneMapper.deleteById(999L)).thenReturn(0);

        boolean result = droneService.deleteDrone(999L);

        assertFalse(result);
    }

    @Test
    void shouldGenerateDroneInfo_withAllFieldsPopulated() {
        Drone generated = droneService.generateDroneInfo();

        assertNotNull(generated);
        assertNotNull(generated.getModel());
        assertNotNull(generated.getName());
        assertNotNull(generated.getManufacturer());
        assertNotNull(generated.getWeight());
        assertNotNull(generated.getMaxSpeed());
        assertNotNull(generated.getMaxAltitude());
        assertNotNull(generated.getFlightRange());
        assertNotNull(generated.getMaxFlightTime());
        assertNotNull(generated.getPropulsionSystem());
        assertNotNull(generated.getControlSystem());
        assertNotNull(generated.getCommunicationProtocol());
        assertNotNull(generated.getStatus());
        assertNotNull(generated.getDescription());
        assertNotNull(generated.getCreateTime());
        assertNotNull(generated.getUpdateTime());
    }

    @Test
    void shouldGenerateDroneInfo_withWeightInValidRange() {
        Drone generated = droneService.generateDroneInfo();

        assertTrue(generated.getWeight().compareTo(new BigDecimal("0.5")) >= 0);
        assertTrue(generated.getWeight().compareTo(new BigDecimal("10.5")) <= 0);
    }

    @Test
    void shouldGenerateDroneInfo_withMaxSpeedInValidRange() {
        Drone generated = droneService.generateDroneInfo();

        assertTrue(generated.getMaxSpeed().compareTo(new BigDecimal("20")) >= 0);
        assertTrue(generated.getMaxSpeed().compareTo(new BigDecimal("100")) <= 0);
    }
}
