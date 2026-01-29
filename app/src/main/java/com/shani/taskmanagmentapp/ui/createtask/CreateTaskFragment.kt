package com.shani.taskmanagmentapp.ui.createtask

import android.Manifest
import android.app.AlertDialog
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.shani.taskmanagmentapp.R
import com.shani.taskmanagmentapp.databinding.FragmentCreateTaskBinding
import com.shani.taskmanagmentapp.utils.Resource
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.shani.taskmanagmentapp.utils.PermissionPrefs
import com.shani.taskmanagmentapp.utils.openAppSettings
import com.shani.taskmanagmentapp.utils.openLocationSettings


@AndroidEntryPoint
class CreateTaskFragment : Fragment(R.layout.fragment_create_task) {

    private var _binding: FragmentCreateTaskBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CreateTaskViewModel by viewModels()
    private var pickedLat: Double? = null
    private var pickedLng: Double? = null

    private val CAMERA_DENY_KEY = "camera_deny"
    private val LOCATION_DENY_KEY = "location_deny"
    private val permPrefs by lazy { PermissionPrefs(requireContext()) }


    private val fused by lazy {
        LocationServices.getFusedLocationProviderClient(requireActivity())
    }
    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val fine = result[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarse = result[Manifest.permission.ACCESS_COARSE_LOCATION] == true

        if (fine || coarse) {
            permPrefs.reset(LOCATION_DENY_KEY)


            if (!com.shani.taskmanagmentapp.utils.isLocationEnabled(requireContext())) {
                Toast.makeText(requireContext(), "Location OFF. Please ON.", Toast.LENGTH_SHORT).show()
                openLocationSettings()
                return@registerForActivityResult
            }

            fetchCurrentLocation()
        } else {
            permPrefs.increaseDenyCount(LOCATION_DENY_KEY)

            val showRationaleFine = shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_FINE_LOCATION)
            val showRationaleCoarse = shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_COARSE_LOCATION)


            if (!showRationaleFine && !showRationaleCoarse) {
                Toast.makeText(requireContext(), "Location blocked. Enable from Settings.", Toast.LENGTH_SHORT).show()
                openAppSettings()
            } else {
                Toast.makeText(requireContext(), "Location permission denied", Toast.LENGTH_SHORT).show()
            }
        }
    }


    private var selectedImageUri: Uri? = null
    private var cameraImageUri: Uri? = null

    private fun showLocationRationaleAndRequest() {
        AlertDialog.Builder(requireContext())
            .setTitle("Location Permission Required")
            .setMessage(
                "This app needs your location to attach it with the task.\n\n" +
                        "Without location, some features may not work properly."
            )
            .setPositiveButton("Allow") { _, _ ->
                locationPermissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private val galleryPicker = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            setSelectedImage(uri)
        }
    }


    private val cameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permPrefs.reset(CAMERA_DENY_KEY)
            openCamera()
        } else {
            permPrefs.increaseDenyCount(CAMERA_DENY_KEY)


            val showRationale = shouldShowRequestPermissionRationale(Manifest.permission.CAMERA)
            if (!showRationale) {
                Toast.makeText(requireContext(), "Camera blocked. Enable from Settings.", Toast.LENGTH_SHORT).show()
                openAppSettings()
            } else {
                Toast.makeText(requireContext(), "Camera permission denied", Toast.LENGTH_SHORT).show()
            }
        }
    }



    private val takePictureLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            cameraImageUri?.let { setSelectedImage(it) }
        } else {

            cameraImageUri = null
        }
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentCreateTaskBinding.bind(view)

        binding.chooseImageField.setOnClickListener {
            showImageSourceDialog()
        }

        binding.btnRemove.setOnClickListener {
            clearSelectedImage()
        }
        binding.getLocationField.setOnClickListener {
            requestLocationAndFetch()
        }


        binding.btnConfirm.setOnClickListener { submitTask() }
        binding.btnCancel.setOnClickListener { findNavController().popBackStack() }

        observeCreateState()
    }


    private fun showCameraRationaleAndRequest() {
        AlertDialog.Builder(requireContext())
            .setTitle("Camera Permission Required")
            .setMessage(
                "Camera access is needed to take a photo for the task.\n\n" +
                        "You can also select an image from gallery."
            )
            .setPositiveButton("Allow") { _, _ ->
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }


    private fun requestLocationAndFetch() {

        if (!com.shani.taskmanagmentapp.utils.isLocationEnabled(requireContext())) {
            Toast.makeText(
                requireContext(),
                "Location is OFF. Please turn it ON.",
                Toast.LENGTH_SHORT
            ).show()
            openLocationSettings()
            return
        }

        val fineGranted = ActivityCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarseGranted = ActivityCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (fineGranted || coarseGranted) {
            permPrefs.reset(LOCATION_DENY_KEY)
            fetchCurrentLocation()
            return
        }

        val deniedCount = permPrefs.getDenyCount(LOCATION_DENY_KEY)
        if (deniedCount > 2) {
            Toast.makeText(
                requireContext(),
                "Location permission blocked. Enable it from Settings.",
                Toast.LENGTH_SHORT
            ).show()
            openAppSettings()
            return
        }

        val showRationale =
            shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_FINE_LOCATION) ||
                    shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_COARSE_LOCATION)

        if (showRationale) {
            showLocationRationaleAndRequest()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    private fun fetchCurrentLocation() {
        binding.txtGetLocation.text = "Fetching location..."
        binding.getLocationField.isEnabled = false

        val fineGranted = ActivityCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val priority = if (fineGranted) Priority.PRIORITY_HIGH_ACCURACY
        else Priority.PRIORITY_BALANCED_POWER_ACCURACY

        fused.getCurrentLocation(priority, null)
            .addOnSuccessListener { location ->
                binding.getLocationField.isEnabled = true

                if (location == null) {
                    binding.txtGetLocation.text = "Unable to fetch location (try again)"
                    Toast.makeText(requireContext(), "Location not available", Toast.LENGTH_SHORT).show()
                    return@addOnSuccessListener
                }

                pickedLat = location.latitude
                pickedLng = location.longitude

                binding.etLatitude.setText(String.format("%.6f", pickedLat))
                binding.etLongitude.setText(String.format("%.6f", pickedLng))

                binding.txtGetLocation.text = "Location captured ✔"
            }
            .addOnFailureListener {
                binding.getLocationField.isEnabled = true
                binding.txtGetLocation.text = "Get current location"
                Toast.makeText(requireContext(), "Failed: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun showImageSourceDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Select Image")
            .setItems(arrayOf("Camera", "Gallery")) { _, which ->
                when (which) {
                    0 -> handleCameraClick()
                    1 -> openGallery()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun handleCameraClick() {

        val isGranted = ActivityCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED

        if (isGranted) {
            permPrefs.reset(CAMERA_DENY_KEY)
            openCamera()
            return
        }

        val deniedCount = permPrefs.getDenyCount(CAMERA_DENY_KEY)
        if (deniedCount > 2) {
            Toast.makeText(
                requireContext(),
                "Camera permission blocked. Enable it from Settings.",
                Toast.LENGTH_SHORT
            ).show()
            openAppSettings()
            return
        }

        val showRationale =
            shouldShowRequestPermissionRationale(Manifest.permission.CAMERA)

        if (showRationale) {
            showCameraRationaleAndRequest()
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }



    private fun openGallery() {
        galleryPicker.launch("image/*")
    }

    private fun openCamera() {
        val uri = createImageUriForCamera()
        cameraImageUri = uri
        takePictureLauncher.launch(uri)
    }

    private fun createImageUriForCamera(): Uri {
        val dir = File(requireContext().cacheDir, "images").apply { mkdirs() }
        val file = File(dir, "IMG_${UUID.randomUUID()}.jpg")

        return FileProvider.getUriForFile(
            requireContext(),
            "${requireContext().packageName}.fileprovider",
            file
        )
    }

    private fun setSelectedImage(uri: Uri) {
        selectedImageUri = uri
        binding.preview.setImageURI(uri)
        binding.preview.visibility = View.VISIBLE
        binding.btnRemove.visibility = View.VISIBLE
    }

    private fun clearSelectedImage() {
        selectedImageUri = null
        cameraImageUri = null
        binding.preview.setImageDrawable(null)
        binding.preview.visibility = View.GONE
        binding.btnRemove.visibility = View.GONE
    }

    private fun submitTask() {
        val title = binding.etTitle.text?.toString()?.trim().orEmpty()
        val description = binding.etDesc.text?.toString()?.trim().orEmpty()

        if (title.isBlank() || description.isBlank() ) {
            Toast.makeText(requireContext(), "Title & Description required", Toast.LENGTH_SHORT).show()
            return
        }


        viewModel.createTask(
            title = title,
            description = description,
            imageUri = selectedImageUri,
            lat = pickedLat,
            lng = pickedLng,
            contentResolver = requireContext().contentResolver
        )

    }

    private fun observeCreateState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.createState.collect { state ->
                    when (state) {
                        is Resource.Loading -> {
                            binding.progressBar.visibility = View.VISIBLE
                            binding.btnConfirm.isEnabled = false
                        }
                        is Resource.Success -> {
                            binding.progressBar.visibility = View.GONE
                            binding.btnConfirm.isEnabled = true
                            Toast.makeText(requireContext(), "Task created!", Toast.LENGTH_SHORT).show()
                            findNavController().popBackStack()
                        }
                        is Resource.Error -> {
                            binding.progressBar.visibility = View.GONE
                            binding.btnConfirm.isEnabled = true
                            Toast.makeText(requireContext(), state.message ?: "Error", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
