package com.shani.taskmanagmentapp.ui.taskdetail

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.navArgs
import coil.load
import com.shani.taskmanagmentapp.R
import com.shani.taskmanagmentapp.databinding.FragmentTaskDetailBinding
import com.shani.taskmanagmentapp.utils.Resource
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.shani.taskmanagmentapp.domain.model.Task

@AndroidEntryPoint
class TaskDetailFragment : Fragment(R.layout.fragment_task_detail), OnMapReadyCallback {

    private var _binding: FragmentTaskDetailBinding? = null
    private val binding get() = _binding!!
    private var googleMap: GoogleMap? = null
    private var taskLatLng: LatLng? = null

    private val viewModel: TaskDetailViewModel by viewModels()
    private val args: TaskDetailFragmentArgs by navArgs()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentTaskDetailBinding.bind(view)

        viewModel.loadTask(args.taskId)
        observeTask()
        val mapFragment = childFragmentManager
            .findFragmentById(R.id.mapFragment) as SupportMapFragment

        mapFragment.getMapAsync(this)

    }
    override fun onMapReady(map: GoogleMap) {
        googleMap = map

        map.uiSettings.isScrollGesturesEnabled = false
        map.uiSettings.isZoomGesturesEnabled = false

        taskLatLng?.let { latLng ->
            map.clear()
            map.addMarker(
                MarkerOptions()
                    .position(latLng)
                    .title("Task Location")
            )
            map.moveCamera(CameraUpdateFactory.newLatLngZoom(latLng, 15f))
        }

        map.setOnMapClickListener {
            taskLatLng?.let { latLng ->
                openInGoogleMaps(latLng)
            }
        }
    }

    private fun observeTask() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.taskState.collect { state ->
                    when (state) {
                        is Resource.Loading -> {
                            binding.progressBar.visibility = View.VISIBLE
                        }
                        is Resource.Success -> {
                            binding.progressBar.visibility = View.GONE
                            val task = state.data
                            if (task != null) bindTask(task)
                            else Toast.makeText(requireContext(), "Task not found", Toast.LENGTH_SHORT).show()
                        }
                        is Resource.Error -> {
                            binding.progressBar.visibility = View.GONE
                            Toast.makeText(
                                requireContext(),
                                state.message ?: "Failed to load task",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            }
        }
    }

    private fun bindTask(task: Task) {
        binding.tvTitle.text = task.title
        binding.tvDescription.text = task.description

        binding.tvLatitude.text = "Lat: ${task.latitude ?: "-"}"
        binding.tvLongitude.text = "Lng: ${task.longitude ?: "-"}"

        val img = task.imageUrl
        if (img.isNullOrBlank()) {
            binding.ivTask.visibility = View.GONE
        } else {
            binding.ivTask.visibility = View.VISIBLE
            binding.ivTask.load(img) { crossfade(true) }
        }

        // Map data
        if (task.latitude != null && task.longitude != null) {
            taskLatLng = LatLng(task.latitude, task.longitude)

            googleMap?.let { map ->
                map.clear()
                map.addMarker(
                    MarkerOptions()
                        .position(taskLatLng!!)
                        .title("Task Location")
                )
                map.moveCamera(CameraUpdateFactory.newLatLngZoom(taskLatLng!!, 15f))
            }
        }
    }

    private fun openInGoogleMaps(latLng: LatLng) {
        val uri = Uri.parse("geo:${latLng.latitude},${latLng.longitude}?q=${latLng.latitude},${latLng.longitude}")
        val intent = Intent(Intent.ACTION_VIEW, uri)
        intent.setPackage("com.google.android.apps.maps")

        if (intent.resolveActivity(requireContext().packageManager) != null) {
            startActivity(intent)
        } else {
            Toast.makeText(requireContext(), "Google Maps not installed", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
