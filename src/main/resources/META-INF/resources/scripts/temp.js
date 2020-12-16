/*
 * Clara Plugin: temp.js
 * XNAT http://www.xnat.org
 * Copyright (c) 2005-2020, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

var config = {
    "project": "project",
    "label": "label",
    "configuration": {
        "parameterizable": ["epochs", "multi_gpu", "learning_rate"],
        "template": {
            "epochs": 300,
            "num_training_epoch_per_valid": 20,
            "train_summary_recording_interval": 0,
            "use_scanning_window": false,
            "multi_gpu": false,
            "learning_rate": 1e-3,
            "train": {
                "loss": {
                    "name": "Dice",
                    "args": {
                        "squared_pred": true,
                        "is_onehot_targets": false
                    }
                },
                "optimizer": {
                    "name": "Adam"
                },
                "lr_policy": {
                    "name": "ReduceLRPoly",
                    "args": {
                        "poly_power": 0.9
                    }
                },
                "model": {
                    "name": "SegResnet",
                    "args": {
                        "num_classes": 10,
                        "use_vae": false,
                        "blocks_down": "1,2,2,4",
                        "blocks_up": "1,1,1",
                        "init_filters": 16,
                        "use_group_norm": true,
                        "use_group_normG": 8,
                        "reg_weight": 1e-5,
                        "dropout_prob": 0.2,
                        "final_activation": "softmax"
                    }
                },
                "pre_transforms": [
                    {
                        "name": "LoadNifty",
                        "args": {
                            "fields": [ "image", "label" ]
                        }
                    },
                    {
                        "name": "VolumeTo4dArray",
                        "args": {
                            "fields": [ "image", "label" ]
                        }
                    },
                    {
                        "name": "ScaleIntensityRange",
                        "args": {
                            "field": "image",
                            "a_min": -1000,
                            "a_max": 1000,
                            "b_min": 0.0,
                            "b_max": 1.0,
                            "clip": true
                        }
                    },
                    {
                        "name": "CropSubVolumeBatchPosNegRatio",
                        "args": {
                            "size": [ 128, 128, 128 ],
                            "image_field": "image",
                            "label_field": "label",
                            "pos": 1,
                            "neg": 1,
                            "batch_size": 1
                        }
                    },
                    {
                        "name": "ScaleIntensityOscillation",
                        "args": {
                            "field": "image",
                            "magnitude": 0.20
                        }
                    }
                ],
                "metrics": [
                    {
                        "name": "DiceMaskedOutput",
                        "args": {
                            "skip_background": true,
                            "is_onehot_targets": false,
                            "is_independent_predictions": false,
                            "tags": [
                                "dice_spleen",
                                "dice_rkidney",
                                "dice_lkidney",
                                "dice_gallbladder",
                                "dice_esophagus",
                                "dice_liver",
                                "dice_stomach",
                                "dice_pancreas",
                                "dice_duodenum"
                            ]
                        }
                    }
                ],
                "image_pipeline": {
                    "name": "ImagePipeline",
                    "args": {
                        "task": "segmentation",
                        "data_list_file_path": "{DATASET_JSON}",
                        "data_file_base_dir": "{DATA_ROOT}",
                        "data_list_key": "training",
                        "crop_size": [ 128, 128, 128 ],
                        "data_format": "channels_first",
                        "num_label_channels": 1,
                        "batch_size": 0,
                        "num_channels": 1,
                        "num_workers": 8,
                        "prefetch_size": 10
                    }
                }
            },
            "validate": {
                "metrics":
                    [
                        {
                            "name": "MetricAverageFromArrayDice",
                            "args": {
                                "name": "mean_dice",
                                "stopping_metric": true,
                                "applied_key": "model",
                                "label_key": "label"
                            }
                        }
                    ],
                "image_pipeline": {
                    "name": "ImagePipeline",
                    "args": {
                        "task": "segmentation",
                        "data_list_file_path": "{DATASET_JSON}",
                        "data_file_base_dir": "{DATA_ROOT}",
                        "data_list_key": "validation",
                        "crop_size": [ 128, 128, 128 ],
                        "data_format": "channels_first",
                        "batch_size": 1,
                        "num_channels": 1,
                        "num_workers": 8,
                        "prefetch_size": 1
                    }
                },
                "pre_transforms": [
                    {
                        "name": "LoadNifty",
                        "args": {
                            "fields": [ "image", "label" ]
                        }
                    },
                    {
                        "name": "VolumeTo4dArray",
                        "args": {
                            "fields": [ "image", "label" ]
                        }
                    },
                    {
                        "name": "ScaleIntensityRange",
                        "args": {
                            "field": "image",
                            "a_min": -1000,
                            "a_max": 1000,
                            "b_min": 0.0,
                            "b_max": 1.0,
                            "clip": true
                        }
                    }
                ],
                "inferer": {
                    "name": "ScanWindowInferer",
                    "args": {
                        "is_channels_first": true,
                        "roi_size": [ 128, 128, 128 ]
                    }
                }
            }
        }
    },
    "dataset": {
        "template": {
            "name": "AbSegCt",
            "quantitative": [
                0,
                1
            ],
            "licence": "CC-BY-SA 4.0",
            "labels": {
                "1": "PZ",
                "2": "TZ",
                "0": "background"
            },
            "release": "1.0 04/05/2018",
            "modality": {
                "1": "ADC",
                "0": "T2"
            },
            "tensorImageSize": "4D",
            "reference": "Miskatonic University",
            "description": "Abdominal segmentation"
        },
        "parameterizable": {
            "training": 70,
            "validation": 20,
            "test": 10
        }
    }
}