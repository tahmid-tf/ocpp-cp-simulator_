-- phpMyAdmin SQL Dump
-- version 5.2.3
-- https://www.phpmyadmin.net/
--
-- Host: localhost:3306
-- Generation Time: Dec 31, 2026 at 12:33 PM
-- Server version: 8.0.30
-- PHP Version: 8.4.28

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `stevedb`
--

-- --------------------------------------------------------

--
-- Table structure for table `address`
--

CREATE TABLE `address` (
  `address_pk` int NOT NULL,
  `street` varchar(1000) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `house_number` varchar(255) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `zip_code` varchar(255) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `city` varchar(255) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `country` varchar(255) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `latitude` decimal(11,8) DEFAULT NULL,
  `longitude` decimal(11,8) DEFAULT NULL,
  `time_zone` varchar(255) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `created_at` timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `updated_at` timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_unicode_ci;

-- --------------------------------------------------------

--
-- Table structure for table `certificate`
--

CREATE TABLE `certificate` (
  `certificate_id` int NOT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `serial_number` varchar(255) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `issuer_name` varchar(500) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `subject_name` varchar(500) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `organization_name` varchar(500) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `common_name` varchar(500) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `key_size` int DEFAULT NULL,
  `valid_from` timestamp NULL DEFAULT NULL,
  `valid_to` timestamp NULL DEFAULT NULL,
  `signature_algorithm` enum('RSA','ECDSA') COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `certificate_chain_pem` mediumtext COLLATE utf8mb3_unicode_ci NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_unicode_ci;

-- --------------------------------------------------------

--
-- Table structure for table `charge_box`
--

CREATE TABLE `charge_box` (
  `charge_box_pk` int NOT NULL,
  `charge_box_id` varchar(255) COLLATE utf8mb3_unicode_ci NOT NULL,
  `endpoint_address` varchar(255) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `ocpp_protocol` varchar(255) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `registration_status` varchar(255) COLLATE utf8mb3_unicode_ci NOT NULL DEFAULT 'Accepted',
  `charge_point_vendor` varchar(255) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `charge_point_model` varchar(255) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `charge_point_serial_number` varchar(255) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `charge_box_serial_number` varchar(255) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `fw_version` varchar(255) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `fw_update_status` varchar(255) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `fw_update_timestamp` timestamp(6) NULL DEFAULT NULL,
  `iccid` varchar(255) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `imsi` varchar(255) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `meter_type` varchar(255) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `meter_serial_number` varchar(255) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `diagnostics_status` varchar(255) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `diagnostics_timestamp` timestamp(6) NULL DEFAULT NULL,
  `last_heartbeat_timestamp` timestamp(6) NULL DEFAULT NULL,
  `description` mediumtext COLLATE utf8mb3_unicode_ci,
  `note` mediumtext COLLATE utf8mb3_unicode_ci,
  `address_pk` int DEFAULT NULL,
  `admin_address` varchar(255) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `insert_connector_status_after_transaction_msg` tinyint(1) DEFAULT '1',
  `security_profile` int DEFAULT '0',
  `auth_password` varchar(255) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `created_at` timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `updated_at` timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  `ocpp_configuration` json DEFAULT NULL COMMENT 'OCPP configuration keys and their values'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_unicode_ci;

--
-- Dumping data for table `charge_box`
--

INSERT INTO `charge_box` (`charge_box_pk`, `charge_box_id`, `endpoint_address`, `ocpp_protocol`, `registration_status`, `charge_point_vendor`, `charge_point_model`, `charge_point_serial_number`, `charge_box_serial_number`, `fw_version`, `fw_update_status`, `fw_update_timestamp`, `iccid`, `imsi`, `meter_type`, `meter_serial_number`, `diagnostics_status`, `diagnostics_timestamp`, `last_heartbeat_timestamp`, `description`, `note`, `address_pk`, `admin_address`, `insert_connector_status_after_transaction_msg`, `security_profile`, `auth_password`, `created_at`, `updated_at`, `ocpp_configuration`) VALUES
(2, 'Z1', NULL, 'ocpp1.6J', 'Accepted', 'PANYUAN', 'PYNEV1.7-AC-DG', 'Z1', 'Z1', 'V03.02.1.29', NULL, NULL, NULL, NULL, 'Eng Chip', 'HT703x', NULL, NULL, '2026-12-31 12:26:10.165000', NULL, NULL, NULL, NULL, 0, 0, NULL, '2026-12-30 09:15:19.340280', '2026-12-31 12:30:32.503172', '{\"QRCode1\": \"\", \"QRCode2\": \"\", \"ResetRetries\": \"2\", \"SignalStrength\": \"0\", \"AuthorizationKey\": \"12345678\", \"ConnectionTimeOut\": \"60\", \"HeartbeatInterval\": \"14400\", \"LocalPreAuthorize\": \"true\", \"NumberOfConnectors\": \"2\", \"StopTxnAlignedData\": \"Energy.Active.Import.Register\", \"StopTxnSampledData\": \"Energy.Active.Import.Register\", \"LocalAuthListEnabled\": \"true\", \"MaxEnergyOnInvalidId\": \"0\", \"LocalAuthorizeOffline\": \"true\", \"MinimumStatusDuration\": \"10\", \"WebSocketPingInterval\": \"54\", \"ConnectorPhaseRotation\": \"NotApplicable\", \"LocalAuthListMaxLength\": \"100\", \"MeterValuesAlignedData\": \"Energy.Active.Import.Register\", \"MeterValuesSampledData\": \"Voltage,Current.Import,Current.Offered,SoC,Power.Active.Import,Energy.Active.Import.Interval,Energy.Active.Import.Register\", \"SendLocalListMaxLength\": \"64\", \"GetConfigurationMaxKeys\": \"64\", \"ClockAlignedDataInterval\": \"300\", \"MeterValueSampleInterval\": \"30\", \"SupportedFeatureProfiles\": \"Core,FirmwareManagement,LocalAuthListManagement,Reservation,SmartCharging,RemoteTrigger\", \"AuthorizationCacheEnabled\": \"false\", \"AuthorizeRemoteTxRequests\": \"false\", \"AllowOfflineTxForUnknownId\": \"false\", \"ChargeProfileMaxStackLevel\": \"3\", \"ChargingScheduleMaxPeriods\": \"8\", \"StopTransactionOnInvalidId\": \"false\", \"TransactionMessageAttempts\": \"3\", \"StopTxnAlignedDataMaxLength\": \"7\", \"StopTxnSampledDataMaxLength\": \"7\", \"MaxChargingProfilesInstalled\": \"9\", \"ReserveConnectorZeroSupported\": \"false\", \"ConnectorPhaseRotationMaxLength\": \"1\", \"MeterValuesAlignedDataMaxLength\": \"7\", \"MeterValuesSampledDataMaxLength\": \"7\", \"TransactionMessageRetryInterval\": \"10\", \"ConnectorSwitch3to1PhaseSupported\": \"false\", \"StopTransactionOnEVSideDisconnect\": \"true\", \"SupportedFeatureProfilesMaxLength\": \"6\", \"UnlockConnectorOnEVSideDisconnect\": \"true\", \"ChargingScheduleAllowedChargingRateUnit\": \"Current\"}');

-- --------------------------------------------------------

--
-- Table structure for table `charge_box_certificate_installed`
--

CREATE TABLE `charge_box_certificate_installed` (
  `id` bigint UNSIGNED NOT NULL,
  `charge_box_pk` int NOT NULL,
  `responded_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `certificate_type` varchar(255) COLLATE utf8mb3_unicode_ci NOT NULL,
  `hash_algorithm` varchar(128) COLLATE utf8mb3_unicode_ci NOT NULL,
  `issuer_name_hash` varchar(128) COLLATE utf8mb3_unicode_ci NOT NULL,
  `issuer_key_hash` varchar(128) COLLATE utf8mb3_unicode_ci NOT NULL,
  `serial_number` varchar(255) COLLATE utf8mb3_unicode_ci NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_unicode_ci;

-- --------------------------------------------------------

--
-- Table structure for table `charge_box_certificate_signed`
--

CREATE TABLE `charge_box_certificate_signed` (
  `certificate_id` int NOT NULL,
  `charge_box_pk` int NOT NULL,
  `accepted` tinyint(1) NOT NULL,
  `responded_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_unicode_ci;

-- --------------------------------------------------------

--
-- Stand-in structure for view `charge_box_certificate_signed_view`
-- (See below for the actual view)
--
CREATE TABLE `charge_box_certificate_signed_view` (
`certificate_id` int
,`created_at` timestamp
,`serial_number` varchar(255)
,`issuer_name` varchar(500)
,`subject_name` varchar(500)
,`organization_name` varchar(500)
,`common_name` varchar(500)
,`key_size` int
,`valid_from` timestamp
,`valid_to` timestamp
,`signature_algorithm` enum('RSA','ECDSA')
,`certificate_chain_pem` mediumtext
,`charge_box_id` varchar(255)
,`charge_box_pk` int
,`accepted` tinyint(1)
,`responded_at` timestamp
);

-- --------------------------------------------------------

--
-- Table structure for table `charge_box_firmware_update_event`
--

CREATE TABLE `charge_box_firmware_update_event` (
  `job_id` int DEFAULT NULL,
  `charge_box_pk` int NOT NULL,
  `event_status` varchar(100) COLLATE utf8mb3_unicode_ci NOT NULL,
  `event_timestamp` timestamp NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_unicode_ci;

-- --------------------------------------------------------

--
-- Table structure for table `charge_box_firmware_update_job`
--

CREATE TABLE `charge_box_firmware_update_job` (
  `job_id` int NOT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `firmware_location` varchar(1000) COLLATE utf8mb3_unicode_ci NOT NULL,
  `retrieve_datetime` timestamp NULL DEFAULT NULL,
  `install_datetime` timestamp NULL DEFAULT NULL,
  `signing_certificate` mediumtext COLLATE utf8mb3_unicode_ci,
  `signature` mediumtext COLLATE utf8mb3_unicode_ci
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_unicode_ci;

-- --------------------------------------------------------

--
-- Table structure for table `charge_box_log_upload_event`
--

CREATE TABLE `charge_box_log_upload_event` (
  `job_id` int DEFAULT NULL,
  `charge_box_pk` int NOT NULL,
  `event_status` varchar(100) COLLATE utf8mb3_unicode_ci NOT NULL,
  `event_timestamp` timestamp NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_unicode_ci;

-- --------------------------------------------------------

--
-- Table structure for table `charge_box_log_upload_job`
--

CREATE TABLE `charge_box_log_upload_job` (
  `job_id` int NOT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `log_type` varchar(100) COLLATE utf8mb3_unicode_ci NOT NULL,
  `remote_location` varchar(1000) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `oldest_timestamp` timestamp NULL DEFAULT NULL,
  `latest_timestamp` timestamp NULL DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_unicode_ci;

-- --------------------------------------------------------

--
-- Table structure for table `charge_box_security_event`
--

CREATE TABLE `charge_box_security_event` (
  `charge_box_pk` int NOT NULL,
  `type` varchar(100) COLLATE utf8mb3_unicode_ci NOT NULL,
  `timestamp` timestamp NOT NULL,
  `tech_info` varchar(500) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `event_timestamp` timestamp NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_unicode_ci;

-- --------------------------------------------------------

--
-- Stand-in structure for view `charge_box_status_event`
-- (See below for the actual view)
--
CREATE TABLE `charge_box_status_event` (
`job_id` int
,`charge_box_pk` int
,`event_status` varchar(100)
,`event_timestamp` timestamp
,`event_type` varchar(14)
);

-- --------------------------------------------------------

--
-- Table structure for table `charging_profile`
--

CREATE TABLE `charging_profile` (
  `charging_profile_pk` int NOT NULL,
  `stack_level` int NOT NULL,
  `charging_profile_purpose` varchar(255) COLLATE utf8mb3_unicode_ci NOT NULL,
  `charging_profile_kind` varchar(255) COLLATE utf8mb3_unicode_ci NOT NULL,
  `recurrency_kind` varchar(255) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `valid_from` timestamp(6) NULL DEFAULT NULL,
  `valid_to` timestamp(6) NULL DEFAULT NULL,
  `duration_in_seconds` int DEFAULT NULL,
  `start_schedule` timestamp(6) NULL DEFAULT NULL,
  `charging_rate_unit` varchar(255) COLLATE utf8mb3_unicode_ci NOT NULL,
  `min_charging_rate` decimal(15,1) DEFAULT NULL,
  `description` varchar(255) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `note` text COLLATE utf8mb3_unicode_ci,
  `created_at` timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `updated_at` timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_unicode_ci;

-- --------------------------------------------------------

--
-- Table structure for table `charging_schedule_period`
--

CREATE TABLE `charging_schedule_period` (
  `charging_profile_pk` int NOT NULL,
  `start_period_in_seconds` int NOT NULL,
  `power_limit` decimal(15,1) NOT NULL,
  `number_phases` int DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_unicode_ci;

-- --------------------------------------------------------

--
-- Table structure for table `connector_charging_profile`
--

CREATE TABLE `connector_charging_profile` (
  `evse_pk` int UNSIGNED NOT NULL,
  `charging_profile_pk` int NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_unicode_ci;

-- --------------------------------------------------------

--
-- Table structure for table `connector_meter_value`
--

CREATE TABLE `connector_meter_value` (
  `evse_pk` int UNSIGNED NOT NULL,
  `transaction_pk` int UNSIGNED DEFAULT NULL,
  `value_timestamp` timestamp(6) NULL DEFAULT NULL,
  `value` text COLLATE utf8mb3_unicode_ci,
  `reading_context` varchar(255) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `format` varchar(255) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `measurand` varchar(255) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `location` varchar(255) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `unit` varchar(255) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `phase` varchar(255) COLLATE utf8mb3_unicode_ci DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_unicode_ci;

--
-- Dumping data for table `connector_meter_value`
--

INSERT INTO `connector_meter_value` (`evse_pk`, `transaction_pk`, `value_timestamp`, `value`, `reading_context`, `format`, `measurand`, `location`, `unit`, `phase`) VALUES
(3, 1, '2026-12-31 07:01:45.000000', '228', 'Sample.Periodic', 'Raw', 'Voltage', NULL, 'V', NULL),
(3, 1, '2026-12-31 07:01:45.000000', '0', 'Sample.Periodic', 'Raw', 'Current.Import', NULL, 'A', NULL),
(3, 1, '2026-12-31 07:01:45.000000', '16', 'Sample.Periodic', 'Raw', 'Current.Offered', NULL, 'A', NULL),
(3, 1, '2026-12-31 07:01:45.000000', '0', 'Sample.Periodic', 'Raw', 'SoC', NULL, 'Percent', NULL),
(3, 1, '2026-12-31 07:01:45.000000', '0', 'Sample.Periodic', 'Raw', 'Power.Active.Import', NULL, 'W', NULL),
(3, 1, '2026-12-31 07:01:45.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Interval', NULL, 'Wh', NULL),
(3, 1, '2026-12-31 07:01:45.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(3, 1, '2026-12-31 07:02:14.000000', '228', 'Sample.Periodic', 'Raw', 'Voltage', NULL, 'V', NULL),
(3, 1, '2026-12-31 07:02:14.000000', '0', 'Sample.Periodic', 'Raw', 'Current.Import', NULL, 'A', NULL),
(3, 1, '2026-12-31 07:02:14.000000', '16', 'Sample.Periodic', 'Raw', 'Current.Offered', NULL, 'A', NULL),
(3, 1, '2026-12-31 07:02:14.000000', '0', 'Sample.Periodic', 'Raw', 'SoC', NULL, 'Percent', NULL),
(3, 1, '2026-12-31 07:02:14.000000', '0', 'Sample.Periodic', 'Raw', 'Power.Active.Import', NULL, 'W', NULL),
(3, 1, '2026-12-31 07:02:14.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Interval', NULL, 'Wh', NULL),
(3, 1, '2026-12-31 07:02:14.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(3, 1, '2026-12-31 07:02:44.000000', '228', 'Sample.Periodic', 'Raw', 'Voltage', NULL, 'V', NULL),
(3, 1, '2026-12-31 07:02:44.000000', '0', 'Sample.Periodic', 'Raw', 'Current.Import', NULL, 'A', NULL),
(3, 1, '2026-12-31 07:02:44.000000', '16', 'Sample.Periodic', 'Raw', 'Current.Offered', NULL, 'A', NULL),
(3, 1, '2026-12-31 07:02:44.000000', '0', 'Sample.Periodic', 'Raw', 'SoC', NULL, 'Percent', NULL),
(3, 1, '2026-12-31 07:02:44.000000', '0', 'Sample.Periodic', 'Raw', 'Power.Active.Import', NULL, 'W', NULL),
(3, 1, '2026-12-31 07:02:44.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Interval', NULL, 'Wh', NULL),
(3, 1, '2026-12-31 07:02:44.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(3, 1, '2026-12-31 07:03:13.000000', '228', 'Sample.Periodic', 'Raw', 'Voltage', NULL, 'V', NULL),
(3, 1, '2026-12-31 07:03:13.000000', '0', 'Sample.Periodic', 'Raw', 'Current.Import', NULL, 'A', NULL),
(3, 1, '2026-12-31 07:03:13.000000', '16', 'Sample.Periodic', 'Raw', 'Current.Offered', NULL, 'A', NULL),
(3, 1, '2026-12-31 07:03:13.000000', '0', 'Sample.Periodic', 'Raw', 'SoC', NULL, 'Percent', NULL),
(3, 1, '2026-12-31 07:03:13.000000', '0', 'Sample.Periodic', 'Raw', 'Power.Active.Import', NULL, 'W', NULL),
(3, 1, '2026-12-31 07:03:13.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Interval', NULL, 'Wh', NULL),
(3, 1, '2026-12-31 07:03:13.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(3, 1, '2026-12-31 07:03:43.000000', '228', 'Sample.Periodic', 'Raw', 'Voltage', NULL, 'V', NULL),
(3, 1, '2026-12-31 07:03:43.000000', '0', 'Sample.Periodic', 'Raw', 'Current.Import', NULL, 'A', NULL),
(3, 1, '2026-12-31 07:03:43.000000', '16', 'Sample.Periodic', 'Raw', 'Current.Offered', NULL, 'A', NULL),
(3, 1, '2026-12-31 07:03:43.000000', '0', 'Sample.Periodic', 'Raw', 'SoC', NULL, 'Percent', NULL),
(3, 1, '2026-12-31 07:03:43.000000', '0', 'Sample.Periodic', 'Raw', 'Power.Active.Import', NULL, 'W', NULL),
(3, 1, '2026-12-31 07:03:43.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Interval', NULL, 'Wh', NULL),
(3, 1, '2026-12-31 07:03:43.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(3, 1, '2026-12-31 07:03:44.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(3, 2, '2026-12-31 07:06:37.000000', '228', 'Sample.Periodic', 'Raw', 'Voltage', NULL, 'V', NULL),
(3, 2, '2026-12-31 07:06:37.000000', '0', 'Sample.Periodic', 'Raw', 'Current.Import', NULL, 'A', NULL),
(3, 2, '2026-12-31 07:06:37.000000', '16', 'Sample.Periodic', 'Raw', 'Current.Offered', NULL, 'A', NULL),
(3, 2, '2026-12-31 07:06:37.000000', '0', 'Sample.Periodic', 'Raw', 'SoC', NULL, 'Percent', NULL),
(3, 2, '2026-12-31 07:06:37.000000', '0', 'Sample.Periodic', 'Raw', 'Power.Active.Import', NULL, 'W', NULL),
(3, 2, '2026-12-31 07:06:37.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Interval', NULL, 'Wh', NULL),
(3, 2, '2026-12-31 07:06:37.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(3, 2, '2026-12-31 07:07:06.000000', '228', 'Sample.Periodic', 'Raw', 'Voltage', NULL, 'V', NULL),
(3, 2, '2026-12-31 07:07:06.000000', '0', 'Sample.Periodic', 'Raw', 'Current.Import', NULL, 'A', NULL),
(3, 2, '2026-12-31 07:07:06.000000', '16', 'Sample.Periodic', 'Raw', 'Current.Offered', NULL, 'A', NULL),
(3, 2, '2026-12-31 07:07:06.000000', '0', 'Sample.Periodic', 'Raw', 'SoC', NULL, 'Percent', NULL),
(3, 2, '2026-12-31 07:07:06.000000', '0', 'Sample.Periodic', 'Raw', 'Power.Active.Import', NULL, 'W', NULL),
(3, 2, '2026-12-31 07:07:06.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Interval', NULL, 'Wh', NULL),
(3, 2, '2026-12-31 07:07:06.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(3, 2, '2026-12-31 07:07:36.000000', '228', 'Sample.Periodic', 'Raw', 'Voltage', NULL, 'V', NULL),
(3, 2, '2026-12-31 07:07:36.000000', '0', 'Sample.Periodic', 'Raw', 'Current.Import', NULL, 'A', NULL),
(3, 2, '2026-12-31 07:07:36.000000', '16', 'Sample.Periodic', 'Raw', 'Current.Offered', NULL, 'A', NULL),
(3, 2, '2026-12-31 07:07:36.000000', '0', 'Sample.Periodic', 'Raw', 'SoC', NULL, 'Percent', NULL),
(3, 2, '2026-12-31 07:07:36.000000', '0', 'Sample.Periodic', 'Raw', 'Power.Active.Import', NULL, 'W', NULL),
(3, 2, '2026-12-31 07:07:36.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Interval', NULL, 'Wh', NULL),
(3, 2, '2026-12-31 07:07:36.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(3, 2, '2026-12-31 07:08:05.000000', '228', 'Sample.Periodic', 'Raw', 'Voltage', NULL, 'V', NULL),
(3, 2, '2026-12-31 07:08:05.000000', '0', 'Sample.Periodic', 'Raw', 'Current.Import', NULL, 'A', NULL),
(3, 2, '2026-12-31 07:08:05.000000', '16', 'Sample.Periodic', 'Raw', 'Current.Offered', NULL, 'A', NULL),
(3, 2, '2026-12-31 07:08:05.000000', '0', 'Sample.Periodic', 'Raw', 'SoC', NULL, 'Percent', NULL),
(3, 2, '2026-12-31 07:08:05.000000', '0', 'Sample.Periodic', 'Raw', 'Power.Active.Import', NULL, 'W', NULL),
(3, 2, '2026-12-31 07:08:05.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Interval', NULL, 'Wh', NULL),
(3, 2, '2026-12-31 07:08:05.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(3, 2, '2026-12-31 07:08:09.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(3, 3, '2026-12-31 07:13:10.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(3, 4, '2026-12-31 07:14:10.000000', '228', 'Sample.Periodic', 'Raw', 'Voltage', NULL, 'V', NULL),
(3, 4, '2026-12-31 07:14:10.000000', '0', 'Sample.Periodic', 'Raw', 'Current.Import', NULL, 'A', NULL),
(3, 4, '2026-12-31 07:14:10.000000', '16', 'Sample.Periodic', 'Raw', 'Current.Offered', NULL, 'A', NULL),
(3, 4, '2026-12-31 07:14:10.000000', '0', 'Sample.Periodic', 'Raw', 'SoC', NULL, 'Percent', NULL),
(3, 4, '2026-12-31 07:14:10.000000', '0', 'Sample.Periodic', 'Raw', 'Power.Active.Import', NULL, 'W', NULL),
(3, 4, '2026-12-31 07:14:10.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Interval', NULL, 'Wh', NULL),
(3, 4, '2026-12-31 07:14:10.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(3, 4, '2026-12-31 07:14:40.000000', '228', 'Sample.Periodic', 'Raw', 'Voltage', NULL, 'V', NULL),
(3, 4, '2026-12-31 07:14:40.000000', '0', 'Sample.Periodic', 'Raw', 'Current.Import', NULL, 'A', NULL),
(3, 4, '2026-12-31 07:14:40.000000', '16', 'Sample.Periodic', 'Raw', 'Current.Offered', NULL, 'A', NULL),
(3, 4, '2026-12-31 07:14:40.000000', '0', 'Sample.Periodic', 'Raw', 'SoC', NULL, 'Percent', NULL),
(3, 4, '2026-12-31 07:14:40.000000', '0', 'Sample.Periodic', 'Raw', 'Power.Active.Import', NULL, 'W', NULL),
(3, 4, '2026-12-31 07:14:40.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Interval', NULL, 'Wh', NULL),
(3, 4, '2026-12-31 07:14:40.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(3, 4, '2026-12-31 07:15:09.000000', '228', 'Sample.Periodic', 'Raw', 'Voltage', NULL, 'V', NULL),
(3, 4, '2026-12-31 07:15:09.000000', '0', 'Sample.Periodic', 'Raw', 'Current.Import', NULL, 'A', NULL),
(3, 4, '2026-12-31 07:15:09.000000', '16', 'Sample.Periodic', 'Raw', 'Current.Offered', NULL, 'A', NULL),
(3, 4, '2026-12-31 07:15:09.000000', '0', 'Sample.Periodic', 'Raw', 'SoC', NULL, 'Percent', NULL),
(3, 4, '2026-12-31 07:15:09.000000', '0', 'Sample.Periodic', 'Raw', 'Power.Active.Import', NULL, 'W', NULL),
(3, 4, '2026-12-31 07:15:09.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Interval', NULL, 'Wh', NULL),
(3, 4, '2026-12-31 07:15:09.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(3, 4, '2026-12-31 07:15:39.000000', '228', 'Sample.Periodic', 'Raw', 'Voltage', NULL, 'V', NULL),
(3, 4, '2026-12-31 07:15:39.000000', '0', 'Sample.Periodic', 'Raw', 'Current.Import', NULL, 'A', NULL),
(3, 4, '2026-12-31 07:15:39.000000', '16', 'Sample.Periodic', 'Raw', 'Current.Offered', NULL, 'A', NULL),
(3, 4, '2026-12-31 07:15:39.000000', '0', 'Sample.Periodic', 'Raw', 'SoC', NULL, 'Percent', NULL),
(3, 4, '2026-12-31 07:15:39.000000', '0', 'Sample.Periodic', 'Raw', 'Power.Active.Import', NULL, 'W', NULL),
(3, 4, '2026-12-31 07:15:39.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Interval', NULL, 'Wh', NULL),
(3, 4, '2026-12-31 07:15:39.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(3, 4, '2026-12-31 07:15:55.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(3, 11, '2026-12-31 07:26:57.000000', '229', 'Sample.Periodic', 'Raw', 'Voltage', NULL, 'V', NULL),
(3, 11, '2026-12-31 07:26:57.000000', '0', 'Sample.Periodic', 'Raw', 'Current.Import', NULL, 'A', NULL),
(3, 11, '2026-12-31 07:26:57.000000', '16', 'Sample.Periodic', 'Raw', 'Current.Offered', NULL, 'A', NULL),
(3, 11, '2026-12-31 07:26:57.000000', '0', 'Sample.Periodic', 'Raw', 'SoC', NULL, 'Percent', NULL),
(3, 11, '2026-12-31 07:26:57.000000', '0', 'Sample.Periodic', 'Raw', 'Power.Active.Import', NULL, 'W', NULL),
(3, 11, '2026-12-31 07:26:57.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Interval', NULL, 'Wh', NULL),
(3, 11, '2026-12-31 07:26:57.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(3, 11, '2026-12-31 07:27:26.000000', '230', 'Sample.Periodic', 'Raw', 'Voltage', NULL, 'V', NULL),
(3, 11, '2026-12-31 07:27:26.000000', '0', 'Sample.Periodic', 'Raw', 'Current.Import', NULL, 'A', NULL),
(3, 11, '2026-12-31 07:27:26.000000', '16', 'Sample.Periodic', 'Raw', 'Current.Offered', NULL, 'A', NULL),
(3, 11, '2026-12-31 07:27:26.000000', '0', 'Sample.Periodic', 'Raw', 'SoC', NULL, 'Percent', NULL),
(3, 11, '2026-12-31 07:27:26.000000', '0', 'Sample.Periodic', 'Raw', 'Power.Active.Import', NULL, 'W', NULL),
(3, 11, '2026-12-31 07:27:26.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Interval', NULL, 'Wh', NULL),
(3, 11, '2026-12-31 07:27:26.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(3, 11, '2026-12-31 07:28:03.000000', '229', 'Sample.Periodic', 'Raw', 'Voltage', NULL, 'V', NULL),
(3, 11, '2026-12-31 07:28:03.000000', '0', 'Sample.Periodic', 'Raw', 'Current.Import', NULL, 'A', NULL),
(3, 11, '2026-12-31 07:28:03.000000', '16', 'Sample.Periodic', 'Raw', 'Current.Offered', NULL, 'A', NULL),
(3, 11, '2026-12-31 07:28:03.000000', '0', 'Sample.Periodic', 'Raw', 'SoC', NULL, 'Percent', NULL),
(3, 11, '2026-12-31 07:28:03.000000', '0', 'Sample.Periodic', 'Raw', 'Power.Active.Import', NULL, 'W', NULL),
(3, 11, '2026-12-31 07:28:03.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Interval', NULL, 'Wh', NULL),
(3, 11, '2026-12-31 07:28:03.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(3, 11, '2026-12-31 07:28:32.000000', '229', 'Sample.Periodic', 'Raw', 'Voltage', NULL, 'V', NULL),
(3, 11, '2026-12-31 07:28:32.000000', '0', 'Sample.Periodic', 'Raw', 'Current.Import', NULL, 'A', NULL),
(3, 11, '2026-12-31 07:28:32.000000', '16', 'Sample.Periodic', 'Raw', 'Current.Offered', NULL, 'A', NULL),
(3, 11, '2026-12-31 07:28:32.000000', '0', 'Sample.Periodic', 'Raw', 'SoC', NULL, 'Percent', NULL),
(3, 11, '2026-12-31 07:28:32.000000', '0', 'Sample.Periodic', 'Raw', 'Power.Active.Import', NULL, 'W', NULL),
(3, 11, '2026-12-31 07:28:32.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Interval', NULL, 'Wh', NULL),
(3, 11, '2026-12-31 07:28:32.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(3, 11, '2026-12-31 07:28:57.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(3, 13, '2026-12-31 07:34:12.000000', '230', 'Sample.Periodic', 'Raw', 'Voltage', NULL, 'V', NULL),
(3, 13, '2026-12-31 07:34:12.000000', '0', 'Sample.Periodic', 'Raw', 'Current.Import', NULL, 'A', NULL),
(3, 13, '2026-12-31 07:34:12.000000', '16', 'Sample.Periodic', 'Raw', 'Current.Offered', NULL, 'A', NULL),
(3, 13, '2026-12-31 07:34:12.000000', '0', 'Sample.Periodic', 'Raw', 'SoC', NULL, 'Percent', NULL),
(3, 13, '2026-12-31 07:34:12.000000', '0', 'Sample.Periodic', 'Raw', 'Power.Active.Import', NULL, 'W', NULL),
(3, 13, '2026-12-31 07:34:12.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Interval', NULL, 'Wh', NULL),
(3, 13, '2026-12-31 07:34:12.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(3, 14, '2026-12-31 07:40:48.000000', '230', 'Sample.Periodic', 'Raw', 'Voltage', NULL, 'V', NULL),
(3, 14, '2026-12-31 07:40:48.000000', '0', 'Sample.Periodic', 'Raw', 'Current.Import', NULL, 'A', NULL),
(3, 14, '2026-12-31 07:40:48.000000', '16', 'Sample.Periodic', 'Raw', 'Current.Offered', NULL, 'A', NULL),
(3, 14, '2026-12-31 07:40:48.000000', '0', 'Sample.Periodic', 'Raw', 'SoC', NULL, 'Percent', NULL),
(3, 14, '2026-12-31 07:40:48.000000', '0', 'Sample.Periodic', 'Raw', 'Power.Active.Import', NULL, 'W', NULL),
(3, 14, '2026-12-31 07:40:48.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Interval', NULL, 'Wh', NULL),
(3, 14, '2026-12-31 07:40:48.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(3, 14, '2026-12-31 07:41:10.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(3, 15, '2026-12-31 07:51:27.000000', '232', 'Sample.Periodic', 'Raw', 'Voltage', NULL, 'V', NULL),
(3, 15, '2026-12-31 07:51:27.000000', '0', 'Sample.Periodic', 'Raw', 'Current.Import', NULL, 'A', NULL),
(3, 15, '2026-12-31 07:51:27.000000', '16', 'Sample.Periodic', 'Raw', 'Current.Offered', NULL, 'A', NULL),
(3, 15, '2026-12-31 07:51:27.000000', '0', 'Sample.Periodic', 'Raw', 'SoC', NULL, 'Percent', NULL),
(3, 15, '2026-12-31 07:51:27.000000', '0', 'Sample.Periodic', 'Raw', 'Power.Active.Import', NULL, 'W', NULL),
(3, 15, '2026-12-31 07:51:27.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Interval', NULL, 'Wh', NULL),
(3, 15, '2026-12-31 07:51:27.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(3, 15, '2026-12-31 07:51:38.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(3, 15, '2026-12-31 07:51:38.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(3, 16, '2026-12-31 07:53:08.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(3, 17, '2026-12-31 08:20:45.000000', '230', 'Sample.Periodic', 'Raw', 'Voltage', NULL, 'V', NULL),
(3, 17, '2026-12-31 08:20:45.000000', '0', 'Sample.Periodic', 'Raw', 'Current.Import', NULL, 'A', NULL),
(3, 17, '2026-12-31 08:20:45.000000', '16', 'Sample.Periodic', 'Raw', 'Current.Offered', NULL, 'A', NULL),
(3, 17, '2026-12-31 08:20:45.000000', '0', 'Sample.Periodic', 'Raw', 'SoC', NULL, 'Percent', NULL),
(3, 17, '2026-12-31 08:20:45.000000', '0', 'Sample.Periodic', 'Raw', 'Power.Active.Import', NULL, 'W', NULL),
(3, 17, '2026-12-31 08:20:45.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Interval', NULL, 'Wh', NULL),
(3, 17, '2026-12-31 08:20:45.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(3, 17, '2026-12-31 08:21:09.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(3, 17, '2026-12-31 08:21:09.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(3, 18, '2026-12-31 08:21:47.000000', '231', 'Sample.Periodic', 'Raw', 'Voltage', NULL, 'V', NULL),
(3, 18, '2026-12-31 08:21:47.000000', '0', 'Sample.Periodic', 'Raw', 'Current.Import', NULL, 'A', NULL),
(3, 18, '2026-12-31 08:21:47.000000', '16', 'Sample.Periodic', 'Raw', 'Current.Offered', NULL, 'A', NULL),
(3, 18, '2026-12-31 08:21:47.000000', '0', 'Sample.Periodic', 'Raw', 'SoC', NULL, 'Percent', NULL),
(3, 18, '2026-12-31 08:21:47.000000', '0', 'Sample.Periodic', 'Raw', 'Power.Active.Import', NULL, 'W', NULL),
(3, 18, '2026-12-31 08:21:47.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Interval', NULL, 'Wh', NULL),
(3, 18, '2026-12-31 08:21:47.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(3, 18, '2026-12-31 08:22:02.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(3, 19, '2026-12-31 08:23:15.000000', '231', 'Sample.Periodic', 'Raw', 'Voltage', NULL, 'V', NULL),
(3, 19, '2026-12-31 08:23:15.000000', '0', 'Sample.Periodic', 'Raw', 'Current.Import', NULL, 'A', NULL),
(3, 19, '2026-12-31 08:23:15.000000', '16', 'Sample.Periodic', 'Raw', 'Current.Offered', NULL, 'A', NULL),
(3, 19, '2026-12-31 08:23:15.000000', '0', 'Sample.Periodic', 'Raw', 'SoC', NULL, 'Percent', NULL),
(3, 19, '2026-12-31 08:23:15.000000', '0', 'Sample.Periodic', 'Raw', 'Power.Active.Import', NULL, 'W', NULL),
(3, 19, '2026-12-31 08:23:15.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Interval', NULL, 'Wh', NULL),
(3, 19, '2026-12-31 08:23:15.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(3, 19, '2026-12-31 08:23:44.000000', '232', 'Sample.Periodic', 'Raw', 'Voltage', NULL, 'V', NULL),
(3, 19, '2026-12-31 08:23:44.000000', '0', 'Sample.Periodic', 'Raw', 'Current.Import', NULL, 'A', NULL),
(3, 19, '2026-12-31 08:23:44.000000', '16', 'Sample.Periodic', 'Raw', 'Current.Offered', NULL, 'A', NULL),
(3, 19, '2026-12-31 08:23:44.000000', '0', 'Sample.Periodic', 'Raw', 'SoC', NULL, 'Percent', NULL),
(3, 19, '2026-12-31 08:23:44.000000', '0', 'Sample.Periodic', 'Raw', 'Power.Active.Import', NULL, 'W', NULL),
(3, 19, '2026-12-31 08:23:44.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Interval', NULL, 'Wh', NULL),
(3, 19, '2026-12-31 08:23:44.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(3, 19, '2026-12-31 08:23:50.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(3, 20, '2026-12-31 08:27:36.000000', '232', 'Sample.Periodic', 'Raw', 'Voltage', NULL, 'V', NULL),
(3, 20, '2026-12-31 08:27:36.000000', '0', 'Sample.Periodic', 'Raw', 'Current.Import', NULL, 'A', NULL),
(3, 20, '2026-12-31 08:27:36.000000', '16', 'Sample.Periodic', 'Raw', 'Current.Offered', NULL, 'A', NULL),
(3, 20, '2026-12-31 08:27:36.000000', '0', 'Sample.Periodic', 'Raw', 'SoC', NULL, 'Percent', NULL),
(3, 20, '2026-12-31 08:27:36.000000', '0', 'Sample.Periodic', 'Raw', 'Power.Active.Import', NULL, 'W', NULL),
(3, 20, '2026-12-31 08:27:36.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Interval', NULL, 'Wh', NULL),
(3, 20, '2026-12-31 08:27:36.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(3, 22, '2026-12-31 10:43:17.000000', '235', 'Sample.Periodic', 'Raw', 'Voltage', NULL, 'V', NULL),
(3, 22, '2026-12-31 10:43:17.000000', '0', 'Sample.Periodic', 'Raw', 'Current.Import', NULL, 'A', NULL),
(3, 22, '2026-12-31 10:43:17.000000', '16', 'Sample.Periodic', 'Raw', 'Current.Offered', NULL, 'A', NULL),
(3, 22, '2026-12-31 10:43:17.000000', '0', 'Sample.Periodic', 'Raw', 'SoC', NULL, 'Percent', NULL),
(3, 22, '2026-12-31 10:43:17.000000', '0', 'Sample.Periodic', 'Raw', 'Power.Active.Import', NULL, 'W', NULL),
(3, 22, '2026-12-31 10:43:17.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Interval', NULL, 'Wh', NULL),
(3, 22, '2026-12-31 10:43:17.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(3, 22, '2026-12-31 10:43:42.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(3, 23, '2026-12-31 10:44:43.000000', '235', 'Sample.Periodic', 'Raw', 'Voltage', NULL, 'V', NULL),
(3, 23, '2026-12-31 10:44:43.000000', '0', 'Sample.Periodic', 'Raw', 'Current.Import', NULL, 'A', NULL),
(3, 23, '2026-12-31 10:44:43.000000', '16', 'Sample.Periodic', 'Raw', 'Current.Offered', NULL, 'A', NULL),
(3, 23, '2026-12-31 10:44:43.000000', '0', 'Sample.Periodic', 'Raw', 'SoC', NULL, 'Percent', NULL),
(3, 23, '2026-12-31 10:44:43.000000', '0', 'Sample.Periodic', 'Raw', 'Power.Active.Import', NULL, 'W', NULL),
(3, 23, '2026-12-31 10:44:43.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Interval', NULL, 'Wh', NULL),
(3, 23, '2026-12-31 10:44:43.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(3, 23, '2026-12-31 10:45:13.000000', '235', 'Sample.Periodic', 'Raw', 'Voltage', NULL, 'V', NULL),
(3, 23, '2026-12-31 10:45:13.000000', '0', 'Sample.Periodic', 'Raw', 'Current.Import', NULL, 'A', NULL),
(3, 23, '2026-12-31 10:45:13.000000', '16', 'Sample.Periodic', 'Raw', 'Current.Offered', NULL, 'A', NULL),
(3, 23, '2026-12-31 10:45:13.000000', '0', 'Sample.Periodic', 'Raw', 'SoC', NULL, 'Percent', NULL),
(3, 23, '2026-12-31 10:45:13.000000', '0', 'Sample.Periodic', 'Raw', 'Power.Active.Import', NULL, 'W', NULL),
(3, 23, '2026-12-31 10:45:13.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Interval', NULL, 'Wh', NULL),
(3, 23, '2026-12-31 10:45:13.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(3, 23, '2026-12-31 10:45:42.000000', '235', 'Sample.Periodic', 'Raw', 'Voltage', NULL, 'V', NULL),
(3, 23, '2026-12-31 10:45:42.000000', '0', 'Sample.Periodic', 'Raw', 'Current.Import', NULL, 'A', NULL),
(3, 23, '2026-12-31 10:45:42.000000', '16', 'Sample.Periodic', 'Raw', 'Current.Offered', NULL, 'A', NULL),
(3, 23, '2026-12-31 10:45:42.000000', '0', 'Sample.Periodic', 'Raw', 'SoC', NULL, 'Percent', NULL),
(3, 23, '2026-12-31 10:45:42.000000', '0', 'Sample.Periodic', 'Raw', 'Power.Active.Import', NULL, 'W', NULL),
(3, 23, '2026-12-31 10:45:42.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Interval', NULL, 'Wh', NULL),
(3, 23, '2026-12-31 10:45:42.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(3, 23, '2026-12-31 10:46:04.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(1, 24, '2026-12-31 11:04:08.000000', '235', 'Sample.Periodic', 'Raw', 'Voltage', NULL, 'V', NULL),
(1, 24, '2026-12-31 11:04:08.000000', '0', 'Sample.Periodic', 'Raw', 'Current.Import', NULL, 'A', NULL),
(1, 24, '2026-12-31 11:04:08.000000', '16', 'Sample.Periodic', 'Raw', 'Current.Offered', NULL, 'A', NULL),
(1, 24, '2026-12-31 11:04:08.000000', '0', 'Sample.Periodic', 'Raw', 'SoC', NULL, 'Percent', NULL),
(1, 24, '2026-12-31 11:04:08.000000', '0', 'Sample.Periodic', 'Raw', 'Power.Active.Import', NULL, 'W', NULL),
(1, 24, '2026-12-31 11:04:08.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Interval', NULL, 'Wh', NULL),
(1, 24, '2026-12-31 11:04:08.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(1, 24, '2026-12-31 11:04:37.000000', '235', 'Sample.Periodic', 'Raw', 'Voltage', NULL, 'V', NULL),
(1, 24, '2026-12-31 11:04:37.000000', '0', 'Sample.Periodic', 'Raw', 'Current.Import', NULL, 'A', NULL),
(1, 24, '2026-12-31 11:04:37.000000', '16', 'Sample.Periodic', 'Raw', 'Current.Offered', NULL, 'A', NULL),
(1, 24, '2026-12-31 11:04:37.000000', '0', 'Sample.Periodic', 'Raw', 'SoC', NULL, 'Percent', NULL),
(1, 24, '2026-12-31 11:04:37.000000', '0', 'Sample.Periodic', 'Raw', 'Power.Active.Import', NULL, 'W', NULL),
(1, 24, '2026-12-31 11:04:37.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Interval', NULL, 'Wh', NULL),
(1, 24, '2026-12-31 11:04:37.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(3, 25, '2026-12-31 11:04:55.000000', '236', 'Sample.Periodic', 'Raw', 'Voltage', NULL, 'V', NULL),
(3, 25, '2026-12-31 11:04:55.000000', '0', 'Sample.Periodic', 'Raw', 'Current.Import', NULL, 'A', NULL),
(3, 25, '2026-12-31 11:04:55.000000', '16', 'Sample.Periodic', 'Raw', 'Current.Offered', NULL, 'A', NULL),
(3, 25, '2026-12-31 11:04:55.000000', '0', 'Sample.Periodic', 'Raw', 'SoC', NULL, 'Percent', NULL),
(3, 25, '2026-12-31 11:04:55.000000', '0', 'Sample.Periodic', 'Raw', 'Power.Active.Import', NULL, 'W', NULL),
(3, 25, '2026-12-31 11:04:55.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Interval', NULL, 'Wh', NULL),
(3, 25, '2026-12-31 11:04:55.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(1, 24, '2026-12-31 11:05:06.000000', '235', 'Sample.Periodic', 'Raw', 'Voltage', NULL, 'V', NULL),
(1, 24, '2026-12-31 11:05:06.000000', '0', 'Sample.Periodic', 'Raw', 'Current.Import', NULL, 'A', NULL),
(1, 24, '2026-12-31 11:05:06.000000', '16', 'Sample.Periodic', 'Raw', 'Current.Offered', NULL, 'A', NULL),
(1, 24, '2026-12-31 11:05:06.000000', '0', 'Sample.Periodic', 'Raw', 'SoC', NULL, 'Percent', NULL),
(1, 24, '2026-12-31 11:05:06.000000', '0', 'Sample.Periodic', 'Raw', 'Power.Active.Import', NULL, 'W', NULL),
(1, 24, '2026-12-31 11:05:06.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Interval', NULL, 'Wh', NULL),
(1, 24, '2026-12-31 11:05:06.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(3, 25, '2026-12-31 11:05:25.000000', '236', 'Sample.Periodic', 'Raw', 'Voltage', NULL, 'V', NULL),
(3, 25, '2026-12-31 11:05:25.000000', '0', 'Sample.Periodic', 'Raw', 'Current.Import', NULL, 'A', NULL),
(3, 25, '2026-12-31 11:05:25.000000', '16', 'Sample.Periodic', 'Raw', 'Current.Offered', NULL, 'A', NULL),
(3, 25, '2026-12-31 11:05:25.000000', '0', 'Sample.Periodic', 'Raw', 'SoC', NULL, 'Percent', NULL),
(3, 25, '2026-12-31 11:05:25.000000', '0', 'Sample.Periodic', 'Raw', 'Power.Active.Import', NULL, 'W', NULL),
(3, 25, '2026-12-31 11:05:25.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Interval', NULL, 'Wh', NULL),
(3, 25, '2026-12-31 11:05:25.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(1, 24, '2026-12-31 11:05:36.000000', '235', 'Sample.Periodic', 'Raw', 'Voltage', NULL, 'V', NULL),
(1, 24, '2026-12-31 11:05:36.000000', '0', 'Sample.Periodic', 'Raw', 'Current.Import', NULL, 'A', NULL),
(1, 24, '2026-12-31 11:05:36.000000', '16', 'Sample.Periodic', 'Raw', 'Current.Offered', NULL, 'A', NULL),
(1, 24, '2026-12-31 11:05:36.000000', '0', 'Sample.Periodic', 'Raw', 'SoC', NULL, 'Percent', NULL),
(1, 24, '2026-12-31 11:05:36.000000', '0', 'Sample.Periodic', 'Raw', 'Power.Active.Import', NULL, 'W', NULL),
(1, 24, '2026-12-31 11:05:36.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Interval', NULL, 'Wh', NULL),
(1, 24, '2026-12-31 11:05:36.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(3, 25, '2026-12-31 11:05:41.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(1, 24, '2026-12-31 11:06:05.000000', '235', 'Sample.Periodic', 'Raw', 'Voltage', NULL, 'V', NULL),
(1, 24, '2026-12-31 11:06:05.000000', '0', 'Sample.Periodic', 'Raw', 'Current.Import', NULL, 'A', NULL),
(1, 24, '2026-12-31 11:06:05.000000', '16', 'Sample.Periodic', 'Raw', 'Current.Offered', NULL, 'A', NULL),
(1, 24, '2026-12-31 11:06:05.000000', '0', 'Sample.Periodic', 'Raw', 'SoC', NULL, 'Percent', NULL),
(1, 24, '2026-12-31 11:06:05.000000', '0', 'Sample.Periodic', 'Raw', 'Power.Active.Import', NULL, 'W', NULL),
(1, 24, '2026-12-31 11:06:05.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Interval', NULL, 'Wh', NULL),
(1, 24, '2026-12-31 11:06:05.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(1, 24, '2026-12-31 11:06:07.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(1, 26, '2026-12-31 11:07:40.000000', '236', 'Sample.Periodic', 'Raw', 'Voltage', NULL, 'V', NULL),
(1, 26, '2026-12-31 11:07:40.000000', '0', 'Sample.Periodic', 'Raw', 'Current.Import', NULL, 'A', NULL),
(1, 26, '2026-12-31 11:07:40.000000', '16', 'Sample.Periodic', 'Raw', 'Current.Offered', NULL, 'A', NULL),
(1, 26, '2026-12-31 11:07:40.000000', '0', 'Sample.Periodic', 'Raw', 'SoC', NULL, 'Percent', NULL),
(1, 26, '2026-12-31 11:07:40.000000', '0', 'Sample.Periodic', 'Raw', 'Power.Active.Import', NULL, 'W', NULL),
(1, 26, '2026-12-31 11:07:40.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Interval', NULL, 'Wh', NULL),
(1, 26, '2026-12-31 11:07:40.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(1, 26, '2026-12-31 11:07:43.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(1, 26, '2026-12-31 11:07:43.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(3, 27, '2026-12-31 11:07:49.000000', '236', 'Sample.Periodic', 'Raw', 'Voltage', NULL, 'V', NULL),
(3, 27, '2026-12-31 11:07:49.000000', '0', 'Sample.Periodic', 'Raw', 'Current.Import', NULL, 'A', NULL),
(3, 27, '2026-12-31 11:07:49.000000', '16', 'Sample.Periodic', 'Raw', 'Current.Offered', NULL, 'A', NULL),
(3, 27, '2026-12-31 11:07:49.000000', '0', 'Sample.Periodic', 'Raw', 'SoC', NULL, 'Percent', NULL),
(3, 27, '2026-12-31 11:07:49.000000', '0', 'Sample.Periodic', 'Raw', 'Power.Active.Import', NULL, 'W', NULL),
(3, 27, '2026-12-31 11:07:49.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Interval', NULL, 'Wh', NULL),
(3, 27, '2026-12-31 11:07:49.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(3, 27, '2026-12-31 11:08:02.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(3, 29, '2026-12-31 11:09:08.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(1, 28, '2026-12-31 11:09:08.000000', '235', 'Sample.Periodic', 'Raw', 'Voltage', NULL, 'V', NULL),
(1, 28, '2026-12-31 11:09:08.000000', '0', 'Sample.Periodic', 'Raw', 'Current.Import', NULL, 'A', NULL),
(1, 28, '2026-12-31 11:09:08.000000', '16', 'Sample.Periodic', 'Raw', 'Current.Offered', NULL, 'A', NULL),
(1, 28, '2026-12-31 11:09:08.000000', '0', 'Sample.Periodic', 'Raw', 'SoC', NULL, 'Percent', NULL),
(1, 28, '2026-12-31 11:09:08.000000', '0', 'Sample.Periodic', 'Raw', 'Power.Active.Import', NULL, 'W', NULL),
(1, 28, '2026-12-31 11:09:08.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Interval', NULL, 'Wh', NULL),
(1, 28, '2026-12-31 11:09:08.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(1, 28, '2026-12-31 11:09:20.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(3, 31, '2026-12-31 11:10:08.000000', '236', 'Sample.Periodic', 'Raw', 'Voltage', NULL, 'V', NULL),
(3, 31, '2026-12-31 11:10:08.000000', '0', 'Sample.Periodic', 'Raw', 'Current.Import', NULL, 'A', NULL),
(3, 31, '2026-12-31 11:10:08.000000', '16', 'Sample.Periodic', 'Raw', 'Current.Offered', NULL, 'A', NULL),
(3, 31, '2026-12-31 11:10:08.000000', '0', 'Sample.Periodic', 'Raw', 'SoC', NULL, 'Percent', NULL),
(3, 31, '2026-12-31 11:10:08.000000', '0', 'Sample.Periodic', 'Raw', 'Power.Active.Import', NULL, 'W', NULL),
(3, 31, '2026-12-31 11:10:08.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Interval', NULL, 'Wh', NULL),
(3, 31, '2026-12-31 11:10:08.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(1, 30, '2026-12-31 11:10:11.000000', '236', 'Sample.Periodic', 'Raw', 'Voltage', NULL, 'V', NULL),
(1, 30, '2026-12-31 11:10:11.000000', '0', 'Sample.Periodic', 'Raw', 'Current.Import', NULL, 'A', NULL),
(1, 30, '2026-12-31 11:10:11.000000', '16', 'Sample.Periodic', 'Raw', 'Current.Offered', NULL, 'A', NULL),
(1, 30, '2026-12-31 11:10:11.000000', '0', 'Sample.Periodic', 'Raw', 'SoC', NULL, 'Percent', NULL),
(1, 30, '2026-12-31 11:10:11.000000', '0', 'Sample.Periodic', 'Raw', 'Power.Active.Import', NULL, 'W', NULL),
(1, 30, '2026-12-31 11:10:11.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Interval', NULL, 'Wh', NULL),
(1, 30, '2026-12-31 11:10:11.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(1, 30, '2026-12-31 11:10:12.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(3, 31, '2026-12-31 11:10:38.000000', '236', 'Sample.Periodic', 'Raw', 'Voltage', NULL, 'V', NULL),
(3, 31, '2026-12-31 11:10:38.000000', '0', 'Sample.Periodic', 'Raw', 'Current.Import', NULL, 'A', NULL),
(3, 31, '2026-12-31 11:10:38.000000', '16', 'Sample.Periodic', 'Raw', 'Current.Offered', NULL, 'A', NULL),
(3, 31, '2026-12-31 11:10:38.000000', '0', 'Sample.Periodic', 'Raw', 'SoC', NULL, 'Percent', NULL),
(3, 31, '2026-12-31 11:10:38.000000', '0', 'Sample.Periodic', 'Raw', 'Power.Active.Import', NULL, 'W', NULL),
(3, 31, '2026-12-31 11:10:38.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Interval', NULL, 'Wh', NULL),
(3, 31, '2026-12-31 11:10:38.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(3, 31, '2026-12-31 11:11:00.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(1, 32, '2026-12-31 11:12:34.000000', '236', 'Sample.Periodic', 'Raw', 'Voltage', NULL, 'V', NULL),
(1, 32, '2026-12-31 11:12:34.000000', '0', 'Sample.Periodic', 'Raw', 'Current.Import', NULL, 'A', NULL),
(1, 32, '2026-12-31 11:12:34.000000', '16', 'Sample.Periodic', 'Raw', 'Current.Offered', NULL, 'A', NULL),
(1, 32, '2026-12-31 11:12:34.000000', '0', 'Sample.Periodic', 'Raw', 'SoC', NULL, 'Percent', NULL),
(1, 32, '2026-12-31 11:12:34.000000', '0', 'Sample.Periodic', 'Raw', 'Power.Active.Import', NULL, 'W', NULL),
(1, 32, '2026-12-31 11:12:34.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Interval', NULL, 'Wh', NULL),
(1, 32, '2026-12-31 11:12:34.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(1, 32, '2026-12-31 11:13:04.000000', '236', 'Sample.Periodic', 'Raw', 'Voltage', NULL, 'V', NULL),
(1, 32, '2026-12-31 11:13:04.000000', '0', 'Sample.Periodic', 'Raw', 'Current.Import', NULL, 'A', NULL),
(1, 32, '2026-12-31 11:13:04.000000', '16', 'Sample.Periodic', 'Raw', 'Current.Offered', NULL, 'A', NULL),
(1, 32, '2026-12-31 11:13:04.000000', '0', 'Sample.Periodic', 'Raw', 'SoC', NULL, 'Percent', NULL),
(1, 32, '2026-12-31 11:13:04.000000', '0', 'Sample.Periodic', 'Raw', 'Power.Active.Import', NULL, 'W', NULL),
(1, 32, '2026-12-31 11:13:04.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Interval', NULL, 'Wh', NULL),
(1, 32, '2026-12-31 11:13:04.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(3, 35, '2026-12-31 11:13:12.000000', '236', 'Sample.Periodic', 'Raw', 'Voltage', NULL, 'V', NULL),
(3, 35, '2026-12-31 11:13:12.000000', '0', 'Sample.Periodic', 'Raw', 'Current.Import', NULL, 'A', NULL),
(3, 35, '2026-12-31 11:13:12.000000', '16', 'Sample.Periodic', 'Raw', 'Current.Offered', NULL, 'A', NULL),
(3, 35, '2026-12-31 11:13:12.000000', '0', 'Sample.Periodic', 'Raw', 'SoC', NULL, 'Percent', NULL),
(3, 35, '2026-12-31 11:13:12.000000', '0', 'Sample.Periodic', 'Raw', 'Power.Active.Import', NULL, 'W', NULL),
(3, 35, '2026-12-31 11:13:12.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Interval', NULL, 'Wh', NULL),
(3, 35, '2026-12-31 11:13:12.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(1, 32, '2026-12-31 11:13:33.000000', '236', 'Sample.Periodic', 'Raw', 'Voltage', NULL, 'V', NULL),
(1, 32, '2026-12-31 11:13:33.000000', '0', 'Sample.Periodic', 'Raw', 'Current.Import', NULL, 'A', NULL),
(1, 32, '2026-12-31 11:13:33.000000', '16', 'Sample.Periodic', 'Raw', 'Current.Offered', NULL, 'A', NULL),
(1, 32, '2026-12-31 11:13:33.000000', '0', 'Sample.Periodic', 'Raw', 'SoC', NULL, 'Percent', NULL),
(1, 32, '2026-12-31 11:13:33.000000', '0', 'Sample.Periodic', 'Raw', 'Power.Active.Import', NULL, 'W', NULL),
(1, 32, '2026-12-31 11:13:33.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Interval', NULL, 'Wh', NULL),
(1, 32, '2026-12-31 11:13:33.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(3, 35, '2026-12-31 11:13:41.000000', '236', 'Sample.Periodic', 'Raw', 'Voltage', NULL, 'V', NULL),
(3, 35, '2026-12-31 11:13:41.000000', '0', 'Sample.Periodic', 'Raw', 'Current.Import', NULL, 'A', NULL),
(3, 35, '2026-12-31 11:13:41.000000', '16', 'Sample.Periodic', 'Raw', 'Current.Offered', NULL, 'A', NULL),
(3, 35, '2026-12-31 11:13:41.000000', '0', 'Sample.Periodic', 'Raw', 'SoC', NULL, 'Percent', NULL),
(3, 35, '2026-12-31 11:13:41.000000', '0', 'Sample.Periodic', 'Raw', 'Power.Active.Import', NULL, 'W', NULL),
(3, 35, '2026-12-31 11:13:41.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Interval', NULL, 'Wh', NULL),
(3, 35, '2026-12-31 11:13:41.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(1, 32, '2026-12-31 11:14:03.000000', '236', 'Sample.Periodic', 'Raw', 'Voltage', NULL, 'V', NULL),
(1, 32, '2026-12-31 11:14:03.000000', '0', 'Sample.Periodic', 'Raw', 'Current.Import', NULL, 'A', NULL),
(1, 32, '2026-12-31 11:14:03.000000', '16', 'Sample.Periodic', 'Raw', 'Current.Offered', NULL, 'A', NULL),
(1, 32, '2026-12-31 11:14:03.000000', '0', 'Sample.Periodic', 'Raw', 'SoC', NULL, 'Percent', NULL),
(1, 32, '2026-12-31 11:14:03.000000', '0', 'Sample.Periodic', 'Raw', 'Power.Active.Import', NULL, 'W', NULL),
(1, 32, '2026-12-31 11:14:03.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Interval', NULL, 'Wh', NULL),
(1, 32, '2026-12-31 11:14:03.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(1, 32, '2026-12-31 11:14:05.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(3, 35, '2026-12-31 11:14:11.000000', '236', 'Sample.Periodic', 'Raw', 'Voltage', NULL, 'V', NULL),
(3, 35, '2026-12-31 11:14:11.000000', '0', 'Sample.Periodic', 'Raw', 'Current.Import', NULL, 'A', NULL),
(3, 35, '2026-12-31 11:14:11.000000', '16', 'Sample.Periodic', 'Raw', 'Current.Offered', NULL, 'A', NULL),
(3, 35, '2026-12-31 11:14:11.000000', '0', 'Sample.Periodic', 'Raw', 'SoC', NULL, 'Percent', NULL),
(3, 35, '2026-12-31 11:14:11.000000', '0', 'Sample.Periodic', 'Raw', 'Power.Active.Import', NULL, 'W', NULL),
(3, 35, '2026-12-31 11:14:11.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Interval', NULL, 'Wh', NULL),
(3, 35, '2026-12-31 11:14:11.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(3, 35, '2026-12-31 11:14:40.000000', '236', 'Sample.Periodic', 'Raw', 'Voltage', NULL, 'V', NULL),
(3, 35, '2026-12-31 11:14:40.000000', '0', 'Sample.Periodic', 'Raw', 'Current.Import', NULL, 'A', NULL),
(3, 35, '2026-12-31 11:14:40.000000', '16', 'Sample.Periodic', 'Raw', 'Current.Offered', NULL, 'A', NULL),
(3, 35, '2026-12-31 11:14:40.000000', '0', 'Sample.Periodic', 'Raw', 'SoC', NULL, 'Percent', NULL),
(3, 35, '2026-12-31 11:14:40.000000', '0', 'Sample.Periodic', 'Raw', 'Power.Active.Import', NULL, 'W', NULL),
(3, 35, '2026-12-31 11:14:40.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Interval', NULL, 'Wh', NULL),
(3, 35, '2026-12-31 11:14:40.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(3, 35, '2026-12-31 11:15:04.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(1, 36, '2026-12-31 11:21:31.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL),
(1, 37, '2026-12-31 12:06:43.000000', '0', 'Sample.Periodic', 'Raw', 'Energy.Active.Import.Register', NULL, 'Wh', NULL);

-- --------------------------------------------------------

--
-- Table structure for table `connector_status`
--

CREATE TABLE `connector_status` (
  `evse_pk` int UNSIGNED NOT NULL,
  `status_timestamp` timestamp(6) NULL DEFAULT NULL,
  `status` varchar(255) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `error_code` varchar(255) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `error_info` varchar(255) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `vendor_id` varchar(255) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `vendor_error_code` varchar(255) COLLATE utf8mb3_unicode_ci DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_unicode_ci;

--
-- Dumping data for table `connector_status`
--

INSERT INTO `connector_status` (`evse_pk`, `status_timestamp`, `status`, `error_code`, `error_info`, `vendor_id`, `vendor_error_code`) VALUES
(1, '2026-12-30 09:19:58.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-30 09:19:58.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-30 09:19:58.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-30 10:32:13.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-30 10:32:13.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-30 10:32:13.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-30 10:34:03.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-30 10:34:03.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-30 10:34:04.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-30 10:54:53.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-30 10:54:53.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-30 10:54:53.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-30 11:07:50.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-30 11:07:50.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-30 11:07:50.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-30 11:14:55.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-30 11:14:55.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-30 11:14:56.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-30 11:16:37.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-30 11:16:37.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-30 11:16:37.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-30 11:23:42.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-30 11:23:42.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-30 11:23:42.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-30 11:37:58.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-30 11:37:58.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-30 11:37:58.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-30 11:50:14.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-30 11:50:14.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-30 11:50:14.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-30 11:53:59.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-30 11:53:59.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-30 11:53:59.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-30 12:36:50.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-30 12:36:50.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-30 12:36:50.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-30 12:37:52.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-30 12:37:52.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-30 12:37:52.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-30 12:39:10.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-30 12:39:10.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-30 12:39:10.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-30 12:43:29.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-30 12:43:29.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-30 12:43:29.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 05:38:39.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 05:38:39.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-31 05:38:35.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 05:42:57.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 05:42:57.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-31 05:42:57.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 06:02:54.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 06:02:54.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-31 06:02:54.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 06:23:18.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 06:23:18.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-31 06:23:18.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 06:25:44.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-31 06:25:44.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 06:25:44.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 06:26:39.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 06:26:39.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-31 06:26:39.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 06:27:46.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-31 06:27:46.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 06:27:46.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 06:39:08.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-31 06:39:08.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 06:39:08.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 06:40:30.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-31 06:40:30.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 06:40:30.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 06:44:21.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 06:44:21.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-31 06:44:21.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 06:48:33.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 06:48:33.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-31 06:48:33.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 06:49:29.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-31 06:49:29.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 06:49:29.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 06:51:15.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-31 06:51:15.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 06:51:15.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 06:51:33.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 06:51:44.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 06:52:00.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 06:53:29.000000', 'Faulted', 'OtherError', 'NULL', 'PANYUAN', '00000000000001'),
(2, '2026-12-31 06:53:34.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 06:53:34.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 06:53:46.000000', 'Faulted', 'OtherError', 'NULL', 'PANYUAN', '00000000000001'),
(3, '2026-12-31 06:53:50.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 06:54:42.000000', 'Faulted', 'OtherError', 'NULL', 'PANYUAN', '00000000000001'),
(2, '2026-12-31 06:54:47.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 06:55:07.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 06:55:07.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 06:55:17.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 06:55:59.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 06:56:36.000000', 'Faulted', 'OtherError', 'NULL', 'PANYUAN', '00000000000001'),
(2, '2026-12-31 06:56:42.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 06:56:49.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 06:56:49.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 06:56:57.000000', 'Faulted', 'OtherError', 'NULL', 'PANYUAN', '00000000000001'),
(3, '2026-12-31 06:57:01.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 06:57:28.000000', 'Faulted', 'OtherError', 'NULL', 'PANYUAN', '00000000000001'),
(2, '2026-12-31 06:57:33.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 06:58:42.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 06:58:42.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 06:59:22.000000', 'Faulted', 'OtherError', 'NULL', 'PANYUAN', '00000000000001'),
(2, '2026-12-31 06:59:27.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 06:59:35.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 06:59:36.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 06:59:47.000000', 'Faulted', 'OtherError', 'NULL', 'PANYUAN', '00000000000001'),
(2, '2026-12-31 06:59:52.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 06:59:52.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 06:59:52.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 07:01:45.000000', 'Charging', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 07:03:45.000000', 'Faulted', 'OtherError', 'NULL', 'PANYUAN', '00000000000001'),
(2, '2026-12-31 07:03:50.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 07:04:23.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 07:04:24.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 07:05:38.000000', 'Faulted', 'OtherError', 'NULL', 'PANYUAN', '00000000000001'),
(2, '2026-12-31 07:05:43.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 07:05:52.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 07:05:53.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 07:06:09.000000', 'Charging', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 07:08:10.000000', 'Faulted', 'OtherError', 'NULL', 'PANYUAN', '00000000000001'),
(2, '2026-12-31 07:08:14.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 07:08:22.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 07:08:22.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 07:12:13.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 07:12:27.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 07:12:59.000000', 'Charging', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 07:13:09.000000', 'Finishing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 07:13:21.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 07:13:36.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 07:13:55.000000', 'Charging', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 07:15:56.000000', 'Faulted', 'OtherError', 'NULL', 'PANYUAN', '00000000000001'),
(2, '2026-12-31 07:16:01.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 07:16:51.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 07:16:51.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 07:17:47.000000', 'Faulted', 'OtherError', 'NULL', 'PANYUAN', '00000000000001'),
(3, '2026-12-31 07:17:51.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 07:18:02.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 07:23:55.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-31 07:23:55.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 07:23:55.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 07:25:15.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 07:26:57.000000', 'Charging', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 07:28:03.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-31 07:28:03.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 07:28:03.000000', 'Charging', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 07:28:57.000000', 'Faulted', 'OtherError', 'NULL', 'PANYUAN', '00000000000001'),
(2, '2026-12-31 07:29:02.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 07:29:24.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 07:29:24.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 07:29:31.000000', 'Charging', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 07:32:47.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 07:32:47.000000', 'Faulted', 'OtherError', 'NULL', 'PANYUAN', '00000000000001'),
(1, '2026-12-31 07:32:47.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 07:33:57.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 07:33:57.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 07:34:11.000000', 'Charging', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 07:35:53.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-31 07:35:53.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 07:35:53.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 07:38:51.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 07:40:48.000000', 'Charging', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 07:41:09.000000', 'Finishing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 07:49:09.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 07:49:09.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-31 07:49:09.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 07:51:27.000000', 'Charging', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 07:51:39.000000', 'Faulted', 'OtherError', 'NULL', 'PANYUAN', '00000000000001'),
(3, '2026-12-31 07:51:42.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 07:53:05.000000', 'Charging', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 07:53:08.000000', 'Finishing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 07:54:20.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-31 07:58:43.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 07:58:43.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 07:58:43.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 08:00:49.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-31 08:00:49.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 08:00:50.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 08:02:37.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 08:02:37.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-31 08:02:37.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 08:04:14.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-31 08:04:14.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 08:04:15.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 08:20:33.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 08:20:45.000000', 'Charging', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 08:21:09.000000', 'Faulted', 'OtherError', 'NULL', 'PANYUAN', '00000000000001'),
(2, '2026-12-31 08:21:14.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 08:21:23.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 08:21:23.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 08:21:42.000000', 'Charging', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 08:22:01.000000', 'Finishing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 08:22:18.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 08:22:25.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 08:22:32.000000', 'Faulted', 'OtherError', 'NULL', 'PANYUAN', '00000000000001'),
(2, '2026-12-31 08:22:37.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 08:22:40.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 08:22:40.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 08:22:59.000000', 'Charging', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 08:23:50.000000', 'Finishing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 08:24:10.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 08:25:10.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 08:26:14.000000', 'Charging', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 08:27:36.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 08:27:36.000000', 'Charging', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-31 08:27:36.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 08:28:39.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 08:28:39.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-31 08:28:39.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 08:30:49.000000', 'Faulted', 'OtherError', 'NULL', 'PANYUAN', '00000000000001'),
(2, '2026-12-31 08:30:54.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 08:31:16.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 08:31:17.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 08:49:16.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 08:49:16.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-31 08:49:16.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 08:53:24.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-31 08:53:24.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 08:53:24.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 08:58:00.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 08:58:00.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-31 08:58:01.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 09:02:09.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 09:02:09.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-31 09:02:09.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 09:45:38.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-31 09:45:38.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 09:45:38.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 09:46:46.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-31 09:46:46.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 09:46:46.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 10:43:05.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 10:43:16.000000', 'Charging', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 10:43:41.000000', 'Finishing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 10:43:53.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 10:44:31.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 10:44:39.000000', 'Charging', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 10:46:03.000000', 'Finishing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 10:46:07.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 11:03:13.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-31 11:03:13.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 11:03:13.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-31 11:04:08.000000', 'Charging', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 11:04:28.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 11:04:55.000000', 'Charging', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 11:05:41.000000', 'Faulted', 'OtherError', 'NULL', 'PANYUAN', '00000000000001'),
(2, '2026-12-31 11:05:46.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 11:06:08.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 11:06:08.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-31 11:06:08.000000', 'Faulted', 'OtherError', 'NULL', 'PANYUAN', '00000000000001'),
(2, '2026-12-31 11:06:13.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 11:06:21.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 11:06:25.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-31 11:06:25.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-31 11:07:13.000000', 'Charging', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 11:07:23.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 11:07:36.000000', 'Charging', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-31 11:07:43.000000', 'Faulted', 'OtherError', 'NULL', 'PANYUAN', '00000000000001'),
(2, '2026-12-31 11:07:48.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 11:08:02.000000', 'Finishing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 11:08:11.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-31 11:08:11.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 11:08:36.000000', 'Faulted', 'OtherError', 'NULL', 'PANYUAN', '00000000000001'),
(3, '2026-12-31 11:08:39.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-31 11:08:42.000000', 'Charging', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 11:08:54.000000', 'Charging', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 11:09:08.000000', 'Faulted', 'OtherError', 'NULL', 'PANYUAN', '00000000000001'),
(2, '2026-12-31 11:09:13.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-31 11:09:19.000000', 'Finishing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 11:09:35.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 11:09:35.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 11:09:44.000000', 'Faulted', 'OtherError', 'NULL', 'PANYUAN', '00000000000001'),
(2, '2026-12-31 11:09:49.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 11:09:50.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 11:09:50.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-31 11:09:53.000000', 'Charging', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 11:10:05.000000', 'Charging', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-31 11:10:12.000000', 'Finishing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 11:11:00.000000', 'Finishing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 11:11:34.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 11:11:52.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-31 11:12:05.000000', 'Charging', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 11:12:16.000000', 'Faulted', 'OtherError', 'NULL', 'PANYUAN', '00000000000001'),
(2, '2026-12-31 11:12:20.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 11:12:43.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 11:12:43.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 11:12:46.000000', 'Faulted', 'OtherError', 'NULL', 'PANYUAN', '00000000000001'),
(3, '2026-12-31 11:12:49.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 11:13:05.000000', 'Charging', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-31 11:14:06.000000', 'Faulted', 'OtherError', 'NULL', 'PANYUAN', '00000000000001'),
(2, '2026-12-31 11:14:11.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 11:15:05.000000', 'Faulted', 'OtherError', 'NULL', 'PANYUAN', '00000000000001'),
(3, '2026-12-31 11:15:24.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 11:15:27.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-31 11:15:27.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 11:18:47.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-31 11:18:47.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 11:18:47.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 11:55:25.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-31 11:55:25.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 11:55:25.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 12:04:21.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 12:04:21.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-31 12:04:21.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 12:09:24.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 12:09:24.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-31 12:09:24.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 12:11:23.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 12:11:23.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-31 12:11:23.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(2, '2026-12-31 12:26:08.000000', 'Available', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(1, '2026-12-31 12:26:08.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000'),
(3, '2026-12-31 12:26:09.000000', 'Preparing', 'NoError', 'NULL', 'PANYUAN', '00000000000000');

-- --------------------------------------------------------

--
-- Table structure for table `evse`
--

CREATE TABLE `evse` (
  `evse_pk` int UNSIGNED NOT NULL,
  `charge_box_id` varchar(255) COLLATE utf8mb3_unicode_ci NOT NULL,
  `evse_id` int NOT NULL,
  `evse_id_external` varchar(255) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `topology_source` enum('ocpp1','ocpp2') COLLATE utf8mb3_unicode_ci NOT NULL,
  `created_at` timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `updated_at` timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_unicode_ci;

--
-- Dumping data for table `evse`
--

INSERT INTO `evse` (`evse_pk`, `charge_box_id`, `evse_id`, `evse_id_external`, `topology_source`, `created_at`, `updated_at`) VALUES
(1, 'Z1', 1, NULL, 'ocpp1', '2026-12-30 09:19:59.428183', '2026-12-30 09:19:59.428183'),
(2, 'Z1', 0, NULL, 'ocpp1', '2026-12-30 09:19:59.454785', '2026-12-30 09:19:59.454785'),
(3, 'Z1', 2, NULL, 'ocpp1', '2026-12-30 09:19:59.465781', '2026-12-30 09:19:59.465781');

-- --------------------------------------------------------

--
-- Table structure for table `evse_connector`
--

CREATE TABLE `evse_connector` (
  `evse_connector_pk` int UNSIGNED NOT NULL,
  `evse_pk` int UNSIGNED NOT NULL,
  `connector_id` int NOT NULL,
  `connector_type` varchar(255) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `connector_format` varchar(255) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `power_type` varchar(255) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `max_voltage` int DEFAULT NULL,
  `max_amperage` int DEFAULT NULL,
  `max_electric_power` int DEFAULT NULL,
  `created_at` timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `updated_at` timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_unicode_ci;

--
-- Dumping data for table `evse_connector`
--

INSERT INTO `evse_connector` (`evse_connector_pk`, `evse_pk`, `connector_id`, `connector_type`, `connector_format`, `power_type`, `max_voltage`, `max_amperage`, `max_electric_power`, `created_at`, `updated_at`) VALUES
(1, 1, 1, NULL, NULL, NULL, NULL, NULL, NULL, '2026-12-30 09:19:59.441190', '2026-12-30 09:19:59.441190'),
(2, 3, 1, NULL, NULL, NULL, NULL, NULL, NULL, '2026-12-30 09:19:59.469345', '2026-12-30 09:19:59.469345');

-- --------------------------------------------------------

--
-- Table structure for table `ev_charge_password`
--

CREATE TABLE `ev_charge_password` (
  `ev_charge_password_pk` tinyint NOT NULL DEFAULT '1',
  `password_hash` varchar(100) COLLATE utf8mb3_unicode_ci NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_unicode_ci;

--
-- Dumping data for table `ev_charge_password`
--

INSERT INTO `ev_charge_password` (`ev_charge_password_pk`, `password_hash`) VALUES
(1, '$2a$10$yLh1r88yZ8vwIh4B6J9PJOGQq6McORQDI//8chEc4eEHK3jq2nAwW');

-- --------------------------------------------------------

--
-- Table structure for table `ev_tariff`
--

CREATE TABLE `ev_tariff` (
  `ev_tariff_pk` int NOT NULL,
  `currency` varchar(3) COLLATE utf8mb3_unicode_ci NOT NULL,
  `price_per_kwh` decimal(12,4) NOT NULL,
  `service_fee_per_kwh` decimal(12,4) NOT NULL DEFAULT '0.0000',
  `valid_from` timestamp(6) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_unicode_ci;

--
-- Dumping data for table `ev_tariff`
--

INSERT INTO `ev_tariff` (`ev_tariff_pk`, `currency`, `price_per_kwh`, `service_fee_per_kwh`, `valid_from`) VALUES
(2, 'BDT', 15.3600, 0.0000, '2026-12-30 10:41:29.929000');

-- --------------------------------------------------------

--
-- Table structure for table `ocpp_tag`
--

CREATE TABLE `ocpp_tag` (
  `ocpp_tag_pk` int NOT NULL,
  `id_tag` varchar(255) COLLATE utf8mb3_unicode_ci NOT NULL,
  `parent_id_tag` varchar(255) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `expiry_date` timestamp(6) NULL DEFAULT NULL,
  `max_active_transaction_count` int NOT NULL DEFAULT '1',
  `note` mediumtext COLLATE utf8mb3_unicode_ci,
  `created_at` timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `updated_at` timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_unicode_ci;

--
-- Dumping data for table `ocpp_tag`
--

INSERT INTO `ocpp_tag` (`ocpp_tag_pk`, `id_tag`, `parent_id_tag`, `expiry_date`, `max_active_transaction_count`, `note`, `created_at`, `updated_at`) VALUES
(3, '175789578', NULL, NULL, 1, 'Test', '2026-12-30 10:46:15.680461', '2026-12-30 10:46:15.680461'),
(4, '179261402', NULL, NULL, 1, 'Card 2', '2026-12-30 10:52:03.366970', '2026-12-31 07:26:33.867465'),
(19, 'PASSWORD', NULL, NULL, -1, 'Charging with password', '2026-12-31 07:49:20.681989', '2026-12-31 07:50:05.037211');

-- --------------------------------------------------------

--
-- Stand-in structure for view `ocpp_tag_activity`
-- (See below for the actual view)
--
CREATE TABLE `ocpp_tag_activity` (
`ocpp_tag_pk` int
,`id_tag` varchar(255)
,`parent_id_tag` varchar(255)
,`expiry_date` timestamp(6)
,`max_active_transaction_count` int
,`note` mediumtext
,`active_transaction_count` bigint
,`in_transaction` int
,`blocked` int
);

-- --------------------------------------------------------

--
-- Table structure for table `reservation`
--

CREATE TABLE `reservation` (
  `reservation_pk` int UNSIGNED NOT NULL,
  `evse_pk` int UNSIGNED NOT NULL,
  `transaction_pk` int UNSIGNED DEFAULT NULL,
  `id_tag` varchar(255) COLLATE utf8mb3_unicode_ci NOT NULL,
  `start_datetime` datetime DEFAULT NULL,
  `expiry_datetime` datetime DEFAULT NULL,
  `status` varchar(255) COLLATE utf8mb3_unicode_ci NOT NULL,
  `status_timestamp` timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `created_at` timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `updated_at` timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_unicode_ci;

-- --------------------------------------------------------

--
-- Table structure for table `schema_version`
--

CREATE TABLE `schema_version` (
  `installed_rank` int NOT NULL,
  `version` varchar(50) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `description` varchar(200) COLLATE utf8mb3_unicode_ci NOT NULL,
  `type` varchar(20) COLLATE utf8mb3_unicode_ci NOT NULL,
  `script` varchar(1000) COLLATE utf8mb3_unicode_ci NOT NULL,
  `checksum` int DEFAULT NULL,
  `installed_by` varchar(100) COLLATE utf8mb3_unicode_ci NOT NULL,
  `installed_on` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `execution_time` int NOT NULL,
  `success` tinyint(1) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_unicode_ci;

--
-- Dumping data for table `schema_version`
--

INSERT INTO `schema_version` (`installed_rank`, `version`, `description`, `type`, `script`, `checksum`, `installed_by`, `installed_on`, `execution_time`, `success`) VALUES
(1, '1.0.5', 'stevedb', 'SQL_BASELINE', 'B1_0_5__stevedb.sql', 1755536181, 'steve', '2026-12-30 08:20:37', 621, 1),
(2, '1.0.6', 'update', 'SQL', 'V1_0_6__update.sql', -593788063, 'steve', '2026-12-30 08:20:38', 41, 1),
(3, '1.0.7', 'update', 'SQL', 'V1_0_7__update.sql', -1929107779, 'steve', '2026-12-30 08:20:38', 25, 1),
(4, '1.0.8', 'update', 'SQL', 'V1_0_8__update.sql', -2006455425, 'steve', '2026-12-30 08:20:38', 143, 1),
(5, '1.0.9', 'update', 'SQL', 'V1_0_9__update.sql', -1302142153, 'steve', '2026-12-30 08:20:38', 25, 1),
(6, '1.1.0', 'update', 'SQL', 'V1_1_0__update.sql', 2128351388, 'steve', '2026-12-30 08:20:38', 69, 1),
(7, '1.1.1', 'ocpp16 security', 'SQL', 'V1_1_1__ocpp16_security.sql', -881151254, 'steve', '2026-12-30 08:20:38', 306, 1),
(8, '1.1.2', 'add created updated', 'SQL', 'V1_1_2__add_created_updated.sql', 1930326448, 'steve', '2026-12-30 08:20:39', 229, 1),
(9, '1.1.3', 'ocpp configuration', 'SQL', 'V1_1_3__ocpp_configuration.sql', 1568649719, 'steve', '2026-12-30 08:20:39', 106, 1),
(10, '1.1.4', 'update', 'SQL', 'V1_1_4__update.sql', -1707052391, 'steve', '2026-12-30 08:20:39', 549, 1),
(11, '1.1.5', 'update', 'SQL', 'V1_1_5__update.sql', 796819361, 'steve', '2026-12-30 08:20:39', 79, 1),
(12, '1.1.6', 'add timezone', 'SQL', 'V1_1_6__add_timezone.sql', -255303314, 'steve', '2026-12-30 08:20:39', 29, 1),
(13, '8.0.0', 'ev tariff', 'SQL', 'V8_0_0__ev_tariff.sql', 2033655105, 'steve', '2026-12-30 10:25:59', 54, 1),
(14, '8.0.1', 'ev charge password', 'SQL', 'V8_0_1__ev_charge_password.sql', -350535827, 'steve', '2026-12-31 07:47:08', 38, 1);

-- --------------------------------------------------------

--
-- Table structure for table `settings`
--

CREATE TABLE `settings` (
  `app_id` varchar(40) COLLATE utf8mb3_unicode_ci NOT NULL,
  `heartbeat_interval_in_seconds` int DEFAULT NULL,
  `hours_to_expire` int DEFAULT NULL,
  `mail_enabled` tinyint(1) DEFAULT '0',
  `mail_host` varchar(255) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `mail_username` varchar(255) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `mail_password` varchar(255) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `mail_from` varchar(255) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `mail_protocol` varchar(255) COLLATE utf8mb3_unicode_ci DEFAULT 'smtp',
  `mail_port` int DEFAULT '25',
  `mail_recipients` text COLLATE utf8mb3_unicode_ci COMMENT 'comma separated list of email addresses',
  `notification_features` text COLLATE utf8mb3_unicode_ci COMMENT 'comma separated list'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_unicode_ci;

--
-- Dumping data for table `settings`
--

INSERT INTO `settings` (`app_id`, `heartbeat_interval_in_seconds`, `hours_to_expire`, `mail_enabled`, `mail_host`, `mail_username`, `mail_password`, `mail_from`, `mail_protocol`, `mail_port`, `mail_recipients`, `notification_features`) VALUES
('U3RlY2tkb3NlblZlcndhbHR1bmc=', 14400, 1, 0, NULL, NULL, NULL, NULL, 'smtp', 25, NULL, NULL);

-- --------------------------------------------------------

--
-- Stand-in structure for view `transaction`
-- (See below for the actual view)
--
CREATE TABLE `transaction` (
`transaction_pk` int unsigned
,`evse_pk` int unsigned
,`id_tag` varchar(255)
,`start_event_timestamp` timestamp(6)
,`start_timestamp` timestamp(6)
,`start_value` varchar(255)
,`stop_event_actor` enum('station','manual')
,`stop_event_timestamp` timestamp(6)
,`stop_timestamp` timestamp(6)
,`stop_value` varchar(255)
,`stop_reason` varchar(255)
);

-- --------------------------------------------------------

--
-- Table structure for table `transaction_start`
--

CREATE TABLE `transaction_start` (
  `transaction_pk` int UNSIGNED NOT NULL,
  `event_timestamp` timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `evse_pk` int UNSIGNED NOT NULL,
  `id_tag` varchar(255) COLLATE utf8mb3_unicode_ci NOT NULL,
  `start_timestamp` timestamp(6) NULL DEFAULT NULL,
  `start_value` varchar(255) COLLATE utf8mb3_unicode_ci DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_unicode_ci;

--
-- Dumping data for table `transaction_start`
--

INSERT INTO `transaction_start` (`transaction_pk`, `event_timestamp`, `evse_pk`, `id_tag`, `start_timestamp`, `start_value`) VALUES
(1, '2026-12-31 07:01:12.198000', 3, '175789578', '2026-12-31 07:01:10.000000', '0'),
(2, '2026-12-31 07:05:59.302000', 3, '179261402', '2026-12-31 07:05:58.000000', '0'),
(3, '2026-12-31 07:12:53.886000', 3, '175789578', '2026-12-31 07:12:52.000000', '0'),
(4, '2026-12-31 07:13:49.479000', 3, '179261402', '2026-12-31 07:13:48.000000', '0'),
(5, '2026-12-31 07:16:58.430000', 3, '179261402', '2026-12-31 07:16:57.000000', '0'),
(6, '2026-12-31 07:17:03.899000', 3, '179261402', '2026-12-31 07:17:03.000000', '0'),
(7, '2026-12-31 07:17:14.543000', 3, '179261402', '2026-12-31 07:17:13.000000', '0'),
(8, '2026-12-31 07:17:21.007000', 3, '179261402', '2026-12-31 07:17:20.000000', '0'),
(9, '2026-12-31 07:25:56.027000', 3, '179261402', '2026-12-31 07:25:55.000000', '0'),
(10, '2026-12-31 07:26:07.932000', 3, '179261402', '2026-12-31 07:26:07.000000', '0'),
(11, '2026-12-31 07:26:40.415000', 3, '179261402', '2026-12-31 07:26:39.000000', '0'),
(12, '2026-12-31 07:29:29.081000', 3, '175789578', '2026-12-31 07:29:28.000000', '0'),
(13, '2026-12-31 07:34:02.575000', 3, '179261402', '2026-12-31 07:34:01.000000', '0'),
(14, '2026-12-31 07:40:43.957000', 3, '179261402', '2026-12-31 07:40:43.000000', '0'),
(15, '2026-12-31 07:51:05.501000', 3, 'PASSWORD', '2026-12-31 07:51:05.000000', '0'),
(16, '2026-12-31 07:53:00.632000', 3, 'PASSWORD', '2026-12-31 07:53:00.000000', '0'),
(17, '2026-12-31 08:20:41.143000', 3, 'PASSWORD', '2026-12-31 08:20:40.000000', '0'),
(18, '2026-12-31 08:21:39.697000', 3, 'PASSWORD', '2026-12-31 08:21:39.000000', '0'),
(19, '2026-12-31 08:22:55.203000', 3, '179261402', '2026-12-31 08:22:54.000000', '0'),
(20, '2026-12-31 08:26:12.299000', 3, 'PASSWORD', '2026-12-31 08:26:11.000000', '0'),
(21, '2026-12-31 08:49:17.664000', 2, '179261402', '2026-12-31 08:37:10.000000', '0'),
(22, '2026-12-31 10:43:14.052000', 3, '179261402', '2026-12-31 10:43:13.000000', '0'),
(23, '2026-12-31 10:44:36.457000', 3, '175789578', '2026-12-31 10:44:35.000000', '0'),
(24, '2026-12-31 11:04:00.881000', 1, '179261402', '2026-12-31 11:03:59.000000', '0'),
(25, '2026-12-31 11:04:52.136000', 3, 'PASSWORD', '2026-12-31 11:04:50.000000', '0'),
(26, '2026-12-31 11:07:08.354000', 1, 'PASSWORD', '2026-12-31 11:07:07.000000', '0'),
(27, '2026-12-31 11:07:34.261000', 3, '179261402', '2026-12-31 11:07:33.000000', '0'),
(28, '2026-12-31 11:08:34.973000', 1, '179261402', '2026-12-31 11:08:33.000000', '0'),
(29, '2026-12-31 11:08:51.294000', 3, '175789578', '2026-12-31 11:08:50.000000', '0'),
(30, '2026-12-31 11:09:42.559000', 1, '179261402', '2026-12-31 11:09:41.000000', '0'),
(31, '2026-12-31 11:10:01.316000', 3, '175789578', '2026-12-31 11:09:59.000000', '0'),
(32, '2026-12-31 11:12:02.980000', 1, '179261402', '2026-12-31 11:12:01.000000', '0'),
(33, '2026-12-31 11:12:13.257000', 3, '179261402', '2026-12-31 11:12:12.000000', '0'),
(34, '2026-12-31 11:12:55.674000', 3, '179261402', '2026-12-31 11:12:54.000000', '0'),
(35, '2026-12-31 11:13:03.309000', 3, '175789578', '2026-12-31 11:13:02.000000', '0'),
(36, '2026-12-31 11:20:31.471000', 1, 'PASSWORD', '2026-12-31 11:20:31.000000', '0'),
(37, '2026-12-31 12:05:44.102000', 1, 'PASSWORD', '2026-12-31 12:05:42.000000', '0');

-- --------------------------------------------------------

--
-- Table structure for table `transaction_stop`
--

CREATE TABLE `transaction_stop` (
  `transaction_pk` int UNSIGNED NOT NULL,
  `event_timestamp` timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `event_actor` enum('station','manual') COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `stop_timestamp` timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `stop_value` varchar(255) COLLATE utf8mb3_unicode_ci NOT NULL,
  `stop_reason` varchar(255) COLLATE utf8mb3_unicode_ci DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_unicode_ci;

--
-- Dumping data for table `transaction_stop`
--

INSERT INTO `transaction_stop` (`transaction_pk`, `event_timestamp`, `event_actor`, `stop_timestamp`, `stop_value`, `stop_reason`) VALUES
(1, '2026-12-31 07:03:46.143000', 'station', '2026-12-31 07:03:44.000000', '0', 'Other'),
(2, '2026-12-31 07:08:10.813000', 'station', '2026-12-31 07:08:09.000000', '0', 'Other'),
(3, '2026-12-31 07:13:11.451000', 'station', '2026-12-31 07:13:10.000000', '0', 'Other'),
(4, '2026-12-31 07:15:56.381000', 'station', '2026-12-31 07:15:55.000000', '0', 'Other'),
(5, '2026-12-31 07:23:05.329955', 'manual', '2026-12-31 07:16:57.000000', '0', 'DeAuthorized'),
(6, '2026-12-31 07:23:05.329955', 'manual', '2026-12-31 07:17:03.000000', '0', 'DeAuthorized'),
(7, '2026-12-31 07:23:05.329955', 'manual', '2026-12-31 07:17:13.000000', '0', 'DeAuthorized'),
(8, '2026-12-31 07:23:05.329955', 'manual', '2026-12-31 07:17:20.000000', '0', 'DeAuthorized'),
(9, '2026-12-31 07:25:56.095000', 'manual', '2026-12-31 07:25:55.000000', '0', 'DeAuthorized'),
(10, '2026-12-31 07:26:07.955000', 'manual', '2026-12-31 07:26:07.000000', '0', 'DeAuthorized'),
(11, '2026-12-31 07:28:57.998000', 'station', '2026-12-31 07:28:57.000000', '0', 'Other'),
(12, '2026-12-31 07:32:48.618000', 'station', '2026-12-31 07:31:31.000000', '0', 'Other'),
(13, '2026-12-31 07:35:53.505000', 'station', '2026-12-31 07:35:16.000000', '0', 'Other'),
(14, '2026-12-31 07:41:10.940000', 'station', '2026-12-31 07:41:10.000000', '0', 'Other'),
(15, '2026-12-31 07:51:39.187000', 'station', '2026-12-31 07:51:38.000000', '0', 'Remote'),
(16, '2026-12-31 07:53:09.488000', 'station', '2026-12-31 07:53:08.000000', '0', 'Other'),
(17, '2026-12-31 08:21:09.676000', 'station', '2026-12-31 08:21:09.000000', '0', 'Remote'),
(18, '2026-12-31 08:22:03.133000', 'station', '2026-12-31 08:22:02.000000', '0', 'Other'),
(19, '2026-12-31 08:23:51.140000', 'station', '2026-12-31 08:23:50.000000', '0', 'Other'),
(20, '2026-12-31 08:28:40.010000', 'station', '2026-12-31 08:28:14.000000', '0', 'Other'),
(21, '2026-12-31 08:49:17.966000', 'station', '2026-12-31 08:39:00.000000', '0', 'Other'),
(22, '2026-12-31 10:43:43.433000', 'station', '2026-12-31 10:43:42.000000', '0', 'Other'),
(23, '2026-12-31 10:46:04.941000', 'station', '2026-12-31 10:46:04.000000', '0', 'Other'),
(24, '2026-12-31 11:06:09.385000', 'station', '2026-12-31 11:06:07.000000', '0', 'Other'),
(25, '2026-12-31 11:05:42.666000', 'station', '2026-12-31 11:05:41.000000', '0', 'Other'),
(26, '2026-12-31 11:07:44.472000', 'station', '2026-12-31 11:07:43.000000', '0', 'Remote'),
(27, '2026-12-31 11:08:03.666000', 'station', '2026-12-31 11:08:02.000000', '0', 'Other'),
(28, '2026-12-31 11:09:22.056000', 'station', '2026-12-31 11:09:20.000000', '0', 'Other'),
(29, '2026-12-31 11:09:09.689000', 'station', '2026-12-31 11:09:08.000000', '0', 'Other'),
(30, '2026-12-31 11:10:13.950000', 'station', '2026-12-31 11:10:12.000000', '0', 'Other'),
(31, '2026-12-31 11:11:01.730000', 'station', '2026-12-31 11:11:00.000000', '0', 'Other'),
(32, '2026-12-31 11:14:07.071000', 'station', '2026-12-31 11:14:05.000000', '0', 'Other'),
(33, '2026-12-31 11:12:13.271000', 'manual', '2026-12-31 11:12:12.000000', '0', 'DeAuthorized'),
(34, '2026-12-31 11:12:55.688000', 'manual', '2026-12-31 11:12:54.000000', '0', 'DeAuthorized'),
(34, '2026-12-31 11:15:06.754000', 'station', '2026-12-31 11:12:54.000000', '0', 'PowerLoss'),
(35, '2026-12-31 11:15:06.242000', 'station', '2026-12-31 11:15:04.000000', '0', 'Other'),
(36, '2026-12-31 11:21:32.045000', 'station', '2026-12-31 11:21:31.000000', '0', 'Other'),
(37, '2026-12-31 12:06:44.880000', 'station', '2026-12-31 12:06:43.000000', '0', 'Other');

-- --------------------------------------------------------

--
-- Table structure for table `transaction_stop_failed`
--

CREATE TABLE `transaction_stop_failed` (
  `transaction_pk` int DEFAULT NULL,
  `charge_box_id` varchar(255) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `event_timestamp` timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `event_actor` enum('station','manual') COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `stop_timestamp` timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `stop_value` varchar(255) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `stop_reason` varchar(255) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `fail_reason` text COLLATE utf8mb3_unicode_ci
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_unicode_ci;

--
-- Dumping data for table `transaction_stop_failed`
--

INSERT INTO `transaction_stop_failed` (`transaction_pk`, `charge_box_id`, `event_timestamp`, `event_actor`, `stop_timestamp`, `stop_value`, `stop_reason`, `fail_reason`) VALUES
(15, 'Z1', '2026-12-31 07:51:39.231000', 'station', '2026-12-31 07:51:38.000000', '0', 'Other', 'The transaction was already stopped by the station'),
(17, 'Z1', '2026-12-31 08:21:09.704000', 'station', '2026-12-31 08:21:09.000000', '0', 'Other', 'The transaction was already stopped by the station'),
(26, 'Z1', '2026-12-31 11:07:44.582000', 'station', '2026-12-31 11:07:43.000000', '0', 'Other', 'The transaction was already stopped by the station');

-- --------------------------------------------------------

--
-- Table structure for table `user`
--

CREATE TABLE `user` (
  `user_pk` int NOT NULL,
  `address_pk` int DEFAULT NULL,
  `first_name` varchar(255) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `last_name` varchar(255) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `birth_day` date DEFAULT NULL,
  `sex` char(1) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `phone` varchar(255) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `e_mail` varchar(255) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `notification_features` text CHARACTER SET utf8mb3 COLLATE utf8mb3_unicode_ci COMMENT 'comma separated list',
  `note` text COLLATE utf8mb3_unicode_ci,
  `created_at` timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `updated_at` timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_unicode_ci;

-- --------------------------------------------------------

--
-- Table structure for table `user_ocpp_tag`
--

CREATE TABLE `user_ocpp_tag` (
  `user_pk` int NOT NULL,
  `ocpp_tag_pk` int NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_unicode_ci;

-- --------------------------------------------------------

--
-- Table structure for table `web_user`
--

CREATE TABLE `web_user` (
  `web_user_pk` int NOT NULL,
  `username` varchar(500) COLLATE utf8mb3_unicode_ci NOT NULL,
  `password` varchar(500) COLLATE utf8mb3_unicode_ci NOT NULL,
  `api_password` varchar(500) COLLATE utf8mb3_unicode_ci DEFAULT NULL,
  `enabled` tinyint(1) NOT NULL,
  `authorities` json NOT NULL,
  `created_at` timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `updated_at` timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6)
) ;

--
-- Dumping data for table `web_user`
--

INSERT INTO `web_user` (`web_user_pk`, `username`, `password`, `api_password`, `enabled`, `authorities`, `created_at`, `updated_at`) VALUES
(1, 'admin', '$2a$10$udUZYpLRYhtRnFomNAIj/u5azxiQiqy9nl03oGeTi4iNj2A.ZYNhe', NULL, 1, '[\"ADMIN\"]', '2026-12-30 08:23:11.484174', '2026-12-30 08:23:11.484174');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `address`
--
ALTER TABLE `address`
  ADD PRIMARY KEY (`address_pk`);

--
-- Indexes for table `certificate`
--
ALTER TABLE `certificate`
  ADD PRIMARY KEY (`certificate_id`),
  ADD KEY `idx_serial_number` (`serial_number`),
  ADD KEY `idx_created_at` (`created_at`),
  ADD KEY `idx_valid_from` (`valid_from`),
  ADD KEY `idx_valid_to` (`valid_to`);

--
-- Indexes for table `charge_box`
--
ALTER TABLE `charge_box`
  ADD PRIMARY KEY (`charge_box_pk`),
  ADD UNIQUE KEY `chargeBoxId_UNIQUE` (`charge_box_id`),
  ADD KEY `chargebox_op_ep_idx` (`ocpp_protocol`,`endpoint_address`),
  ADD KEY `FK_charge_box_address_apk` (`address_pk`);

--
-- Indexes for table `charge_box_certificate_installed`
--
ALTER TABLE `charge_box_certificate_installed`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_charge_box_pk` (`charge_box_pk`),
  ADD KEY `idx_certificate_type` (`certificate_type`);

--
-- Indexes for table `charge_box_certificate_signed`
--
ALTER TABLE `charge_box_certificate_signed`
  ADD KEY `certificate_id` (`certificate_id`),
  ADD KEY `charge_box_pk` (`charge_box_pk`);

--
-- Indexes for table `charge_box_firmware_update_event`
--
ALTER TABLE `charge_box_firmware_update_event`
  ADD KEY `idx_job_id` (`job_id`),
  ADD KEY `idx_charge_box_pk` (`charge_box_pk`),
  ADD KEY `idx_event_status` (`event_status`),
  ADD KEY `idx_event_timestamp` (`event_timestamp`);

--
-- Indexes for table `charge_box_firmware_update_job`
--
ALTER TABLE `charge_box_firmware_update_job`
  ADD PRIMARY KEY (`job_id`);

--
-- Indexes for table `charge_box_log_upload_event`
--
ALTER TABLE `charge_box_log_upload_event`
  ADD KEY `idx_job_id` (`job_id`),
  ADD KEY `idx_charge_box_pk` (`charge_box_pk`),
  ADD KEY `idx_event_status` (`event_status`),
  ADD KEY `idx_event_timestamp` (`event_timestamp`);

--
-- Indexes for table `charge_box_log_upload_job`
--
ALTER TABLE `charge_box_log_upload_job`
  ADD PRIMARY KEY (`job_id`);

--
-- Indexes for table `charge_box_security_event`
--
ALTER TABLE `charge_box_security_event`
  ADD KEY `idx_charge_box_pk` (`charge_box_pk`),
  ADD KEY `idx_type` (`type`),
  ADD KEY `idx_timestamp` (`timestamp`);

--
-- Indexes for table `charging_profile`
--
ALTER TABLE `charging_profile`
  ADD PRIMARY KEY (`charging_profile_pk`);

--
-- Indexes for table `charging_schedule_period`
--
ALTER TABLE `charging_schedule_period`
  ADD UNIQUE KEY `UQ_charging_schedule_period` (`charging_profile_pk`,`start_period_in_seconds`);

--
-- Indexes for table `connector_charging_profile`
--
ALTER TABLE `connector_charging_profile`
  ADD UNIQUE KEY `UQ_connector_charging_profile` (`evse_pk`,`charging_profile_pk`),
  ADD KEY `FK_connector_charging_profile_charging_profile_pk` (`charging_profile_pk`);

--
-- Indexes for table `connector_meter_value`
--
ALTER TABLE `connector_meter_value`
  ADD KEY `FK_tid_cm_idx` (`transaction_pk`),
  ADD KEY `cmv_value_timestamp_idx` (`value_timestamp`),
  ADD KEY `FK_cmv_evse_pk_idx` (`evse_pk`);

--
-- Indexes for table `connector_status`
--
ALTER TABLE `connector_status`
  ADD KEY `FK_cs_evse_pk_idx` (`evse_pk`),
  ADD KEY `connector_status_epk_st_idx` (`evse_pk`,`status_timestamp`);

--
-- Indexes for table `evse`
--
ALTER TABLE `evse`
  ADD PRIMARY KEY (`evse_pk`),
  ADD UNIQUE KEY `evse_pk_UNIQUE` (`evse_pk`),
  ADD UNIQUE KEY `evse_cbid_source_eid_UNIQUE` (`charge_box_id`,`topology_source`,`evse_id`);

--
-- Indexes for table `evse_connector`
--
ALTER TABLE `evse_connector`
  ADD PRIMARY KEY (`evse_connector_pk`),
  ADD UNIQUE KEY `evse_connector_pk_UNIQUE` (`evse_connector_pk`),
  ADD UNIQUE KEY `evse_connector_epk_cid_UNIQUE` (`evse_pk`,`connector_id`);

--
-- Indexes for table `ev_charge_password`
--
ALTER TABLE `ev_charge_password`
  ADD PRIMARY KEY (`ev_charge_password_pk`);

--
-- Indexes for table `ev_tariff`
--
ALTER TABLE `ev_tariff`
  ADD PRIMARY KEY (`ev_tariff_pk`),
  ADD UNIQUE KEY `ev_tariff_valid_from_uq` (`currency`,`valid_from`);

--
-- Indexes for table `ocpp_tag`
--
ALTER TABLE `ocpp_tag`
  ADD PRIMARY KEY (`ocpp_tag_pk`),
  ADD UNIQUE KEY `idTag_UNIQUE` (`id_tag`),
  ADD KEY `user_expiryDate_idx` (`expiry_date`),
  ADD KEY `FK_ocpp_tag_parent_id_tag` (`parent_id_tag`);

--
-- Indexes for table `reservation`
--
ALTER TABLE `reservation`
  ADD PRIMARY KEY (`reservation_pk`),
  ADD UNIQUE KEY `reservation_pk_UNIQUE` (`reservation_pk`),
  ADD UNIQUE KEY `transaction_pk_UNIQUE` (`transaction_pk`),
  ADD KEY `FK_idTag_r_idx` (`id_tag`),
  ADD KEY `reservation_start_idx` (`start_datetime`),
  ADD KEY `reservation_expiry_idx` (`expiry_datetime`),
  ADD KEY `reservation_status_idx` (`status`),
  ADD KEY `FK_evse_pk_reserv_idx` (`evse_pk`);

--
-- Indexes for table `schema_version`
--
ALTER TABLE `schema_version`
  ADD PRIMARY KEY (`installed_rank`),
  ADD KEY `schema_version_s_idx` (`success`);

--
-- Indexes for table `settings`
--
ALTER TABLE `settings`
  ADD PRIMARY KEY (`app_id`),
  ADD UNIQUE KEY `settings_id_UNIQUE` (`app_id`);

--
-- Indexes for table `transaction_start`
--
ALTER TABLE `transaction_start`
  ADD PRIMARY KEY (`transaction_pk`),
  ADD UNIQUE KEY `transaction_pk_UNIQUE` (`transaction_pk`),
  ADD KEY `idTag_idx` (`id_tag`),
  ADD KEY `transaction_start_idx` (`start_timestamp`),
  ADD KEY `evse_pk_idx` (`evse_pk`);

--
-- Indexes for table `transaction_stop`
--
ALTER TABLE `transaction_stop`
  ADD PRIMARY KEY (`transaction_pk`,`event_timestamp`);

--
-- Indexes for table `user`
--
ALTER TABLE `user`
  ADD PRIMARY KEY (`user_pk`),
  ADD KEY `FK_user_address_apk` (`address_pk`);

--
-- Indexes for table `user_ocpp_tag`
--
ALTER TABLE `user_ocpp_tag`
  ADD PRIMARY KEY (`user_pk`,`ocpp_tag_pk`),
  ADD UNIQUE KEY `ocpp_tag_pk` (`ocpp_tag_pk`);

--
-- Indexes for table `web_user`
--
ALTER TABLE `web_user`
  ADD PRIMARY KEY (`web_user_pk`),
  ADD UNIQUE KEY `username` (`username`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `address`
--
ALTER TABLE `address`
  MODIFY `address_pk` int NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `certificate`
--
ALTER TABLE `certificate`
  MODIFY `certificate_id` int NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `charge_box`
--
ALTER TABLE `charge_box`
  MODIFY `charge_box_pk` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT for table `charge_box_certificate_installed`
--
ALTER TABLE `charge_box_certificate_installed`
  MODIFY `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `charge_box_firmware_update_job`
--
ALTER TABLE `charge_box_firmware_update_job`
  MODIFY `job_id` int NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `charge_box_log_upload_job`
--
ALTER TABLE `charge_box_log_upload_job`
  MODIFY `job_id` int NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `charging_profile`
--
ALTER TABLE `charging_profile`
  MODIFY `charging_profile_pk` int NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `evse`
--
ALTER TABLE `evse`
  MODIFY `evse_pk` int UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT for table `evse_connector`
--
ALTER TABLE `evse_connector`
  MODIFY `evse_connector_pk` int UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT for table `ev_tariff`
--
ALTER TABLE `ev_tariff`
  MODIFY `ev_tariff_pk` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT for table `ocpp_tag`
--
ALTER TABLE `ocpp_tag`
  MODIFY `ocpp_tag_pk` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=43;

--
-- AUTO_INCREMENT for table `reservation`
--
ALTER TABLE `reservation`
  MODIFY `reservation_pk` int UNSIGNED NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `transaction_start`
--
ALTER TABLE `transaction_start`
  MODIFY `transaction_pk` int UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=38;

--
-- AUTO_INCREMENT for table `user`
--
ALTER TABLE `user`
  MODIFY `user_pk` int NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `web_user`
--
ALTER TABLE `web_user`
  MODIFY `web_user_pk` int NOT NULL AUTO_INCREMENT;

-- --------------------------------------------------------

--
-- Structure for view `charge_box_certificate_signed_view`
--
DROP TABLE IF EXISTS `charge_box_certificate_signed_view`;

CREATE ALGORITHM=UNDEFINED DEFINER=`steve`@`localhost` SQL SECURITY DEFINER VIEW `charge_box_certificate_signed_view`  AS SELECT `c`.`certificate_id` AS `certificate_id`, `c`.`created_at` AS `created_at`, `c`.`serial_number` AS `serial_number`, `c`.`issuer_name` AS `issuer_name`, `c`.`subject_name` AS `subject_name`, `c`.`organization_name` AS `organization_name`, `c`.`common_name` AS `common_name`, `c`.`key_size` AS `key_size`, `c`.`valid_from` AS `valid_from`, `c`.`valid_to` AS `valid_to`, `c`.`signature_algorithm` AS `signature_algorithm`, `c`.`certificate_chain_pem` AS `certificate_chain_pem`, `cb`.`charge_box_id` AS `charge_box_id`, `cbcs`.`charge_box_pk` AS `charge_box_pk`, `cbcs`.`accepted` AS `accepted`, `cbcs`.`responded_at` AS `responded_at` FROM ((`certificate` `c` join `charge_box_certificate_signed` `cbcs` on((`cbcs`.`certificate_id` = `c`.`certificate_id`))) join `charge_box` `cb` on((`cb`.`charge_box_pk` = `cbcs`.`charge_box_pk`))) ;

-- --------------------------------------------------------

--
-- Structure for view `charge_box_status_event`
--
DROP TABLE IF EXISTS `charge_box_status_event`;

CREATE ALGORITHM=UNDEFINED DEFINER=`steve`@`localhost` SQL SECURITY DEFINER VIEW `charge_box_status_event`  AS SELECT `charge_box_firmware_update_event`.`job_id` AS `job_id`, `charge_box_firmware_update_event`.`charge_box_pk` AS `charge_box_pk`, `charge_box_firmware_update_event`.`event_status` AS `event_status`, `charge_box_firmware_update_event`.`event_timestamp` AS `event_timestamp`, 'FirmwareUpdate' AS `event_type` FROM `charge_box_firmware_update_event`union all select `charge_box_log_upload_event`.`job_id` AS `job_id`,`charge_box_log_upload_event`.`charge_box_pk` AS `charge_box_pk`,`charge_box_log_upload_event`.`event_status` AS `event_status`,`charge_box_log_upload_event`.`event_timestamp` AS `event_timestamp`,'LogUpload' AS `event_type` from `charge_box_log_upload_event`  ;

-- --------------------------------------------------------

--
-- Structure for view `ocpp_tag_activity`
--
DROP TABLE IF EXISTS `ocpp_tag_activity`;

CREATE ALGORITHM=UNDEFINED DEFINER=`steve`@`localhost` SQL SECURITY DEFINER VIEW `ocpp_tag_activity`  AS SELECT `o`.`ocpp_tag_pk` AS `ocpp_tag_pk`, `o`.`id_tag` AS `id_tag`, `o`.`parent_id_tag` AS `parent_id_tag`, `o`.`expiry_date` AS `expiry_date`, `o`.`max_active_transaction_count` AS `max_active_transaction_count`, `o`.`note` AS `note`, count(`t`.`id_tag`) AS `active_transaction_count`, (case when (count(`t`.`id_tag`) > 0) then 1 else 0 end) AS `in_transaction`, (case when (`o`.`max_active_transaction_count` = 0) then 1 else 0 end) AS `blocked` FROM (`ocpp_tag` `o` left join `transaction` `t` on(((`o`.`id_tag` = `t`.`id_tag`) and (`t`.`stop_timestamp` is null) and (`t`.`stop_value` is null)))) GROUP BY `o`.`ocpp_tag_pk`, `o`.`parent_id_tag`, `o`.`expiry_date`, `o`.`max_active_transaction_count`, `o`.`note` ;

-- --------------------------------------------------------

--
-- Structure for view `transaction`
--
DROP TABLE IF EXISTS `transaction`;

CREATE ALGORITHM=UNDEFINED DEFINER=`steve`@`localhost` SQL SECURITY DEFINER VIEW `transaction`  AS SELECT `tx1`.`transaction_pk` AS `transaction_pk`, `tx1`.`evse_pk` AS `evse_pk`, `tx1`.`id_tag` AS `id_tag`, `tx1`.`event_timestamp` AS `start_event_timestamp`, `tx1`.`start_timestamp` AS `start_timestamp`, `tx1`.`start_value` AS `start_value`, `tx2`.`event_actor` AS `stop_event_actor`, `tx2`.`event_timestamp` AS `stop_event_timestamp`, `tx2`.`stop_timestamp` AS `stop_timestamp`, `tx2`.`stop_value` AS `stop_value`, `tx2`.`stop_reason` AS `stop_reason` FROM (`transaction_start` `tx1` left join `transaction_stop` `tx2` on(((`tx1`.`transaction_pk` = `tx2`.`transaction_pk`) and (`tx2`.`event_timestamp` = (select max(`s2`.`event_timestamp`) from `transaction_stop` `s2` where (`tx2`.`transaction_pk` = `s2`.`transaction_pk`)))))) ;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `charge_box`
--
ALTER TABLE `charge_box`
  ADD CONSTRAINT `FK_charge_box_address_apk` FOREIGN KEY (`address_pk`) REFERENCES `address` (`address_pk`) ON DELETE SET NULL;

--
-- Constraints for table `charge_box_certificate_installed`
--
ALTER TABLE `charge_box_certificate_installed`
  ADD CONSTRAINT `charge_box_certificate_installed_ibfk_1` FOREIGN KEY (`charge_box_pk`) REFERENCES `charge_box` (`charge_box_pk`) ON DELETE CASCADE;

--
-- Constraints for table `charge_box_certificate_signed`
--
ALTER TABLE `charge_box_certificate_signed`
  ADD CONSTRAINT `charge_box_certificate_signed_ibfk_1` FOREIGN KEY (`certificate_id`) REFERENCES `certificate` (`certificate_id`) ON DELETE CASCADE,
  ADD CONSTRAINT `charge_box_certificate_signed_ibfk_2` FOREIGN KEY (`charge_box_pk`) REFERENCES `charge_box` (`charge_box_pk`) ON DELETE CASCADE;

--
-- Constraints for table `charge_box_firmware_update_event`
--
ALTER TABLE `charge_box_firmware_update_event`
  ADD CONSTRAINT `charge_box_firmware_update_event_ibfk_1` FOREIGN KEY (`job_id`) REFERENCES `charge_box_firmware_update_job` (`job_id`) ON DELETE CASCADE,
  ADD CONSTRAINT `charge_box_firmware_update_event_ibfk_2` FOREIGN KEY (`charge_box_pk`) REFERENCES `charge_box` (`charge_box_pk`) ON DELETE CASCADE;

--
-- Constraints for table `charge_box_log_upload_event`
--
ALTER TABLE `charge_box_log_upload_event`
  ADD CONSTRAINT `charge_box_log_upload_event_ibfk_1` FOREIGN KEY (`job_id`) REFERENCES `charge_box_log_upload_job` (`job_id`) ON DELETE CASCADE,
  ADD CONSTRAINT `charge_box_log_upload_event_ibfk_2` FOREIGN KEY (`charge_box_pk`) REFERENCES `charge_box` (`charge_box_pk`) ON DELETE CASCADE;

--
-- Constraints for table `charge_box_security_event`
--
ALTER TABLE `charge_box_security_event`
  ADD CONSTRAINT `charge_box_security_event_ibfk_1` FOREIGN KEY (`charge_box_pk`) REFERENCES `charge_box` (`charge_box_pk`) ON DELETE CASCADE;

--
-- Constraints for table `charging_schedule_period`
--
ALTER TABLE `charging_schedule_period`
  ADD CONSTRAINT `FK_charging_schedule_period_charging_profile_pk` FOREIGN KEY (`charging_profile_pk`) REFERENCES `charging_profile` (`charging_profile_pk`) ON DELETE CASCADE;

--
-- Constraints for table `connector_charging_profile`
--
ALTER TABLE `connector_charging_profile`
  ADD CONSTRAINT `FK_connector_charging_profile_charging_profile_pk` FOREIGN KEY (`charging_profile_pk`) REFERENCES `charging_profile` (`charging_profile_pk`),
  ADD CONSTRAINT `FK_connector_charging_profile_evse_pk` FOREIGN KEY (`evse_pk`) REFERENCES `evse` (`evse_pk`) ON DELETE CASCADE;

--
-- Constraints for table `connector_meter_value`
--
ALTER TABLE `connector_meter_value`
  ADD CONSTRAINT `FK_cmv_evse_pk` FOREIGN KEY (`evse_pk`) REFERENCES `evse` (`evse_pk`) ON DELETE CASCADE,
  ADD CONSTRAINT `FK_tid_cm` FOREIGN KEY (`transaction_pk`) REFERENCES `transaction_start` (`transaction_pk`) ON DELETE SET NULL;

--
-- Constraints for table `connector_status`
--
ALTER TABLE `connector_status`
  ADD CONSTRAINT `FK_cs_evse_pk` FOREIGN KEY (`evse_pk`) REFERENCES `evse` (`evse_pk`) ON DELETE CASCADE;

--
-- Constraints for table `evse`
--
ALTER TABLE `evse`
  ADD CONSTRAINT `FK_evse_charge_box_cbid` FOREIGN KEY (`charge_box_id`) REFERENCES `charge_box` (`charge_box_id`) ON DELETE CASCADE;

--
-- Constraints for table `evse_connector`
--
ALTER TABLE `evse_connector`
  ADD CONSTRAINT `FK_evse_connector_evse_pk` FOREIGN KEY (`evse_pk`) REFERENCES `evse` (`evse_pk`) ON DELETE CASCADE;

--
-- Constraints for table `ocpp_tag`
--
ALTER TABLE `ocpp_tag`
  ADD CONSTRAINT `FK_ocpp_tag_parent_id_tag` FOREIGN KEY (`parent_id_tag`) REFERENCES `ocpp_tag` (`id_tag`);

--
-- Constraints for table `reservation`
--
ALTER TABLE `reservation`
  ADD CONSTRAINT `FK_evse_pk_reserv` FOREIGN KEY (`evse_pk`) REFERENCES `evse` (`evse_pk`) ON DELETE CASCADE,
  ADD CONSTRAINT `FK_reservation_ocpp_tag_id_tag` FOREIGN KEY (`id_tag`) REFERENCES `ocpp_tag` (`id_tag`) ON DELETE CASCADE,
  ADD CONSTRAINT `FK_transaction_pk_r` FOREIGN KEY (`transaction_pk`) REFERENCES `transaction_start` (`transaction_pk`);

--
-- Constraints for table `transaction_start`
--
ALTER TABLE `transaction_start`
  ADD CONSTRAINT `FK_evse_pk_t` FOREIGN KEY (`evse_pk`) REFERENCES `evse` (`evse_pk`) ON DELETE CASCADE,
  ADD CONSTRAINT `FK_transaction_ocpp_tag_id_tag` FOREIGN KEY (`id_tag`) REFERENCES `ocpp_tag` (`id_tag`) ON DELETE CASCADE;

--
-- Constraints for table `transaction_stop`
--
ALTER TABLE `transaction_stop`
  ADD CONSTRAINT `FK_transaction_stop_transaction_pk` FOREIGN KEY (`transaction_pk`) REFERENCES `transaction_start` (`transaction_pk`) ON DELETE CASCADE;

--
-- Constraints for table `user`
--
ALTER TABLE `user`
  ADD CONSTRAINT `FK_user_address_apk` FOREIGN KEY (`address_pk`) REFERENCES `address` (`address_pk`) ON DELETE SET NULL;

--
-- Constraints for table `user_ocpp_tag`
--
ALTER TABLE `user_ocpp_tag`
  ADD CONSTRAINT `user_ocpp_tag_ibfk_1` FOREIGN KEY (`user_pk`) REFERENCES `user` (`user_pk`) ON DELETE CASCADE,
  ADD CONSTRAINT `user_ocpp_tag_ibfk_2` FOREIGN KEY (`ocpp_tag_pk`) REFERENCES `ocpp_tag` (`ocpp_tag_pk`) ON DELETE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
